import { registerPlugin } from '@capacitor/core';
import type { PluginListenerHandle } from '@capacitor/core';

export interface TagReadEvent {
  epc: string;
  rssi: string;
  tid: string;
  count: number;
  ant: string;
}

export interface ChainwayUHFPlugin {
  initialize(): Promise<{ success: boolean; message: string; version?: string }>;

  startScan(): Promise<{ success: boolean; message: string }>;

  stopScan(): Promise<{ success: boolean; message: string }>;

  readSingleTag(): Promise<{
    success: boolean;
    epc: string;
    rssi: string;
    tid: string;
    count: number;
  }>;

  setPower(options: { power: number }): Promise<{ success: boolean; power: number }>;

  getPower(): Promise<{ success: boolean; power: number }>;

  free(): Promise<{ success: boolean; message: string }>;

  getLogs(): Promise<{ logs: string[] }>;

  clearLogs(): Promise<{ success: boolean }>;

  addListener(
    eventName: 'tagRead',
    listenerFunc: (event: TagReadEvent) => void,
  ): Promise<PluginListenerHandle> & PluginListenerHandle;

  removeAllListeners(): Promise<void>;
}

const ChainwayUHF = registerPlugin<ChainwayUHFPlugin>('ChainwayUHF');

export default ChainwayUHF;
