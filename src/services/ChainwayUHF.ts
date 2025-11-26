import { registerPlugin } from '@capacitor/core';

export interface ChainwayUHFPlugin {
  powerOn(): Promise<{ success: boolean }>;
  powerOff(): Promise<{ success: boolean }>;
  scanSingle(): Promise<{ epc: string; tid: string }>;
  addTriggerListener(callback: (data: { epc: string; tid: string }) => void): Promise<void>;
}

const ChainwayUHF = registerPlugin<ChainwayUHFPlugin>('ChainwayUHF', {
  web: () => import('./web').then(m => new m.ChainwayUHFWeb()),
});

export default ChainwayUHF;
