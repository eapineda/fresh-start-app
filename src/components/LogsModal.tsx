import { useState, useEffect } from 'react';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { ScrollArea } from '@/components/ui/scroll-area';
import ChainwayUHF from '@/plugins/chainway-uhf';
import { FileText, Trash2, RefreshCw } from 'lucide-react';

export function LogsModal() {
  const [logs, setLogs] = useState<string[]>([]);
  const [isOpen, setIsOpen] = useState(false);
  const [isRefreshing, setIsRefreshing] = useState(false);

  const fetchLogs = async () => {
    try {
      setIsRefreshing(true);
      console.log('LogsModal: Calling ChainwayUHF.getLogs()...');
      const result = await ChainwayUHF.getLogs();
      console.log('LogsModal: Received', result.logs?.length || 0, 'logs');
      setLogs(result.logs || []);

      if (!result.logs || result.logs.length === 0) {
        console.warn('LogsModal: No logs returned from plugin');
      }
    } catch (error: any) {
      console.error('LogsModal: Failed to fetch logs:', error);
      console.error('LogsModal: Error details:', JSON.stringify(error));
      // Show error in logs display
      setLogs([`ERROR: Failed to fetch logs: ${error?.message || String(error)}`]);
    } finally {
      setIsRefreshing(false);
    }
  };

  const clearLogs = async () => {
    try {
      await ChainwayUHF.clearLogs();
      setLogs([]);
    } catch (error) {
      console.error('Failed to clear logs:', error);
    }
  };

  useEffect(() => {
    if (isOpen) {
      fetchLogs();
    }
  }, [isOpen]);

  return (
    <Dialog open={isOpen} onOpenChange={setIsOpen}>
      <DialogTrigger asChild>
        <Button variant="outline" size="icon" className="fixed bottom-4 right-4">
          <FileText className="h-4 w-4" />
        </Button>
      </DialogTrigger>
      <DialogContent className="max-w-3xl max-h-[80vh]">
        <DialogHeader>
          <DialogTitle>Application Logs</DialogTitle>
          <DialogDescription>
            View detailed logs from the UHF scanner plugin
          </DialogDescription>
        </DialogHeader>
        <div className="flex gap-2 mb-4">
          <Button
            onClick={fetchLogs}
            disabled={isRefreshing}
            variant="outline"
            size="sm"
          >
            <RefreshCw className={`h-4 w-4 mr-2 ${isRefreshing ? 'animate-spin' : ''}`} />
            Refresh
          </Button>
          <Button onClick={clearLogs} variant="destructive" size="sm">
            <Trash2 className="h-4 w-4 mr-2" />
            Clear Logs
          </Button>
        </div>
        <ScrollArea className="h-[500px] w-full rounded-md border p-4">
          {logs.length === 0 ? (
            <div className="text-sm space-y-2">
              <p className="text-muted-foreground">No logs available yet.</p>
              <p className="text-xs text-muted-foreground">
                Logs should appear here when the plugin is used.
                If you see this after using the app, the plugin may not be loading correctly.
              </p>
              <p className="text-xs text-blue-600 font-mono">
                Try: Press "Refresh" or use the scanner buttons
              </p>
            </div>
          ) : (
            <div className="space-y-1">
              {logs.map((log, index) => (
                <div
                  key={index}
                  className={`font-mono text-xs p-1 rounded ${
                    log.includes('ERROR')
                      ? 'text-red-600 bg-red-50'
                      : log.includes('WARN')
                      ? 'text-yellow-600 bg-yellow-50'
                      : 'text-gray-700'
                  }`}
                >
                  {log}
                </div>
              ))}
            </div>
          )}
        </ScrollArea>
      </DialogContent>
    </Dialog>
  );
}
