import { useState, useEffect } from 'react';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import ChainwayUHF from '@/plugins/chainway-uhf';
import type { TagReadEvent } from '@/plugins/chainway-uhf';
import { useToast } from '@/hooks/use-toast';

const Index = () => {
  const [epc, setEpc] = useState<string>('');
  const [tid, setTid] = useState<string>('');
  const [rssi, setRssi] = useState<string>('');
  const [isScanning, setIsScanning] = useState(false);
  const { toast } = useToast();

  useEffect(() => {
    // Initialize the UHF reader when component mounts
    const initReader = async () => {
      try {
        const result = await ChainwayUHF.initialize();
        if (result.success) {
          console.log('UHF Reader initialized successfully');
          toast({
            title: 'UHF Reader Ready',
            description: result.message + (result.version ? ` (${result.version})` : ''),
          });

          // Setup tag read listener
          await ChainwayUHF.addListener('tagRead', (event: TagReadEvent) => {
            console.log('Tag detected:', event);
            setEpc(event.epc);
            setTid(event.tid);
            setRssi(event.rssi);
          });
        }
      } catch (error: any) {
        console.error('Failed to initialize UHF reader:', error);
        toast({
          title: 'Initialization Error',
          description: error?.message || 'Failed to initialize UHF reader',
          variant: 'destructive',
        });
      }
    };

    initReader();

    // Cleanup: free resources when component unmounts
    return () => {
      ChainwayUHF.stopScan().catch(console.error);
      ChainwayUHF.free().catch(console.error);
      ChainwayUHF.removeAllListeners();
    };
  }, [toast]);

  const handleScan = async () => {
    setIsScanning(true);
    try {
      const result = await ChainwayUHF.readSingleTag();
      if (result.success) {
        setEpc(result.epc);
        setTid(result.tid);
        setRssi(result.rssi);
        toast({
          title: 'Tag Found',
          description: `EPC: ${result.epc.substring(0, 12)}...`,
        });
      }
    } catch (error: any) {
      console.error('Scan failed:', error);
      toast({
        title: 'Scan Failed',
        description: error?.message || 'No tag detected within range',
        variant: 'destructive',
      });
    } finally {
      setIsScanning(false);
    }
  };

  const handleStartContinuousScan = async () => {
    try {
      const result = await ChainwayUHF.startScan();
      if (result.success) {
        setIsScanning(true);
        toast({
          title: 'Scanning Started',
          description: 'Continuous scanning active',
        });
      }
    } catch (error: any) {
      console.error('Failed to start scan:', error);
      toast({
        title: 'Scan Error',
        description: error?.message || 'Failed to start scanning',
        variant: 'destructive',
      });
    }
  };

  const handleStopScan = async () => {
    try {
      const result = await ChainwayUHF.stopScan();
      if (result.success) {
        setIsScanning(false);
        toast({
          title: 'Scanning Stopped',
          description: result.message,
        });
      }
    } catch (error: any) {
      console.error('Failed to stop scan:', error);
    }
  };

  const handleReset = () => {
    setEpc('');
    setTid('');
    setRssi('');
  };

  return (
    <div className="min-h-screen bg-background flex flex-col items-center justify-center p-6">
      <div className="w-full max-w-md space-y-8">
        <div className="text-center">
          <h1 className="text-3xl font-bold text-foreground mb-2">C72 UHF Scanner</h1>
          <p className="text-muted-foreground">Chainway RFID Reader</p>
        </div>

        <Card className="p-8 space-y-6 bg-card border-border">
          {(epc || tid) && (
            <div className="space-y-4 p-4 bg-secondary/50 rounded-lg border border-border">
              <div className="space-y-1">
                <p className="text-sm text-muted-foreground font-mono">EPC:</p>
                <p className="text-lg font-mono text-foreground break-all">{epc || '—'}</p>
              </div>
              <div className="space-y-1">
                <p className="text-sm text-muted-foreground font-mono">TID:</p>
                <p className="text-lg font-mono text-foreground break-all">{tid || '—'}</p>
              </div>
              {rssi && (
                <div className="space-y-1">
                  <p className="text-sm text-muted-foreground font-mono">RSSI:</p>
                  <p className="text-lg font-mono text-foreground">{rssi}</p>
                </div>
              )}
            </div>
          )}

          {!epc && !tid && (
            <div className="p-8 text-center text-muted-foreground">
              <p>Press SCAN SINGLE or START CONTINUOUS</p>
            </div>
          )}

          <div className="space-y-3">
            <Button
              onClick={handleScan}
              disabled={isScanning}
              className="w-full h-20 text-xl font-bold"
              variant="default"
            >
              {isScanning ? 'SCANNING...' : 'SCAN SINGLE'}
            </Button>

            <div className="grid grid-cols-2 gap-3">
              <Button
                onClick={handleStartContinuousScan}
                disabled={isScanning}
                className="h-14 text-sm font-semibold"
                variant="secondary"
              >
                START CONTINUOUS
              </Button>

              <Button
                onClick={handleStopScan}
                disabled={!isScanning}
                className="h-14 text-sm font-semibold"
                variant="secondary"
              >
                STOP SCAN
              </Button>
            </div>

            <Button
              onClick={handleReset}
              variant="outline"
              className="w-full h-12 text-base"
            >
              RESET
            </Button>
          </div>
        </Card>

        <div className="text-center text-xs text-muted-foreground">
          <p>Max range: 5 meters • EPC Gen2</p>
        </div>
      </div>
    </div>
  );
};

export default Index;
