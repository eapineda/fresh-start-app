import { WebPlugin } from '@capacitor/core';
import type { ChainwayUHFPlugin } from './ChainwayUHF';

export class ChainwayUHFWeb extends WebPlugin implements ChainwayUHFPlugin {
  async powerOn(): Promise<{ success: boolean }> {
    console.log('Web: powerOn called (simulation)');
    return { success: true };
  }

  async powerOff(): Promise<{ success: boolean }> {
    console.log('Web: powerOff called (simulation)');
    return { success: true };
  }

  async scanSingle(): Promise<{ epc: string; tid: string }> {
    console.log('Web: scanSingle called (simulation)');
    // Simulate a scan with dummy data for web testing
    await new Promise(resolve => setTimeout(resolve, 500));
    return {
      epc: 'E280116060000020957C5A7B',
      tid: 'E2003411605200004145FFB1'
    };
  }

  async addTriggerListener(callback: (data: { epc: string; tid: string }) => void): Promise<void> {
    console.log('Web: addTriggerListener called (simulation)');
    // Simulate trigger press after 2 seconds for testing
    setTimeout(() => {
      callback({
        epc: 'E280116060000020957C5A7B',
        tid: 'E2003411605200004145FFB1'
      });
    }, 2000);
  }
}
