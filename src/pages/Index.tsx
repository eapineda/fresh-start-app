import { useState, useEffect } from 'react';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import ChainwayUHF from '@/services/ChainwayUHF';
import { useToast } from '@/hooks/use-toast';

const Index = () => {
  const [epc, setEpc] = useState<string>('');
  const [tid, setTid] = useState<string>('');
  const [isScanning, setIsScanning] = useState(false);
  const { toast } = useToast();

  useEffect(() => {
    // Power on the reader when component mounts
    const initReader = async () => {
      try {
        const result = await ChainwayUHF.powerOn();
        if (result.success) {
          console.log('UHF Reader powered on successfully');
          
          // Setup trigger listener
          ChainwayUHF.addTriggerListener((data) => {
            console.log('Trigger pressed, tag detected:', data);
            setEpc(data.epc);
            setTid(data.tid);
          });
        }
      } catch (error) {
        console.error('Failed to power on UHF reader:', error);
        toast({
          title: 'Error',
          description: 'Failed to initialize UHF reader',
          variant: 'destructive',
        });
      }
    };

    initReader();

    // Cleanup: power off when component unmounts
    return () => {
      ChainwayUHF.powerOff().catch(console.error);
    };
  }, [toast]);

  const handleScan = async () => {
    setIsScanning(true);
    try {
      const result = await ChainwayUHF.scanSingle();
      setEpc(result.epc);
      setTid(result.tid);
    } catch (error) {
      console.error('Scan failed:', error);
      toast({
        title: 'Scan Failed',
        description: 'No tag detected within range',
        variant: 'destructive',
      });
    } finally {
      setIsScanning(false);
    }
  };

  const handleReset = () => {
    setEpc('');
    setTid('');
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
            </div>
          )}

          {!epc && !tid && (
            <div className="p-8 text-center text-muted-foreground">
              <p>Press SCAN or use physical trigger</p>
            </div>
          )}

          <div className="space-y-4">
            <Button
              onClick={handleScan}
              disabled={isScanning}
              className="w-full h-24 text-2xl font-bold"
              variant="default"
            >
              {isScanning ? 'SCANNING...' : 'SCAN NOW'}
            </Button>

            <Button
              onClick={handleReset}
              variant="outline"
              className="w-full h-14 text-lg"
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
