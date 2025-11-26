package app.lovable.chainway;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.JSObject;

// Import Chainway SDK classes
import com.rscja.deviceapi.RFIDWithUHFUART;
import com.rscja.deviceapi.entity.UHFTAGInfo;
import com.rscja.deviceapi.interfaces.KeyEventCallback;
import android.view.KeyEvent;

@CapacitorPlugin(name = "ChainwayUHF")
public class ChainwayUHFPlugin extends Plugin {
    
    private RFIDWithUHFUART uhfReader;
    private boolean isReaderPowered = false;

    @Override
    public void load() {
        super.load();
        // Initialize the UHF reader
        try {
            uhfReader = RFIDWithUHFUART.getInstance();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @PluginMethod
    public void powerOn(PluginCall call) {
        try {
            if (uhfReader == null) {
                uhfReader = RFIDWithUHFUART.getInstance();
            }
            
            // Initialize the reader with default settings
            boolean success = uhfReader.init();
            
            if (success) {
                isReaderPowered = true;
                
                // Set power level (range: 0-30 dBm, using 30 for max 5m range)
                uhfReader.setPower(30);
                
                // Set session and target for optimal single tag reading
                uhfReader.setSession(1); // Session 1 for fast reading
                uhfReader.setTarget(0);  // Target A
                
                JSObject ret = new JSObject();
                ret.put("success", true);
                call.resolve(ret);
            } else {
                call.reject("Failed to initialize UHF reader");
            }
        } catch (Exception e) {
            call.reject("Error powering on: " + e.getMessage());
        }
    }

    @PluginMethod
    public void powerOff(PluginCall call) {
        try {
            if (uhfReader != null && isReaderPowered) {
                uhfReader.free();
                isReaderPowered = false;
            }
            
            JSObject ret = new JSObject();
            ret.put("success", true);
            call.resolve(ret);
        } catch (Exception e) {
            call.reject("Error powering off: " + e.getMessage());
        }
    }

    @PluginMethod
    public void scanSingle(PluginCall call) {
        try {
            if (!isReaderPowered || uhfReader == null) {
                call.reject("UHF reader not initialized");
                return;
            }

            // Start inventory for single tag
            boolean started = uhfReader.startInventoryTag();
            
            if (!started) {
                call.reject("Failed to start scan");
                return;
            }

            // Read tag data (EPC + TID)
            UHFTAGInfo tagInfo = uhfReader.readTagFromBuffer();
            
            // Stop inventory
            uhfReader.stopInventory();

            if (tagInfo != null) {
                String epc = tagInfo.getEPC();
                
                // Read TID memory bank (bank 2)
                String tid = uhfReader.readData(
                    "00",        // password
                    2,           // memory bank (2 = TID)
                    0,           // start address
                    6,           // length (6 words = 12 bytes for TID)
                    epc
                );

                JSObject ret = new JSObject();
                ret.put("epc", epc != null ? epc : "");
                ret.put("tid", tid != null ? tid : "");
                call.resolve(ret);
            } else {
                call.reject("No tag detected within range");
            }
        } catch (Exception e) {
            // Make sure to stop inventory on error
            if (uhfReader != null) {
                uhfReader.stopInventory();
            }
            call.reject("Scan error: " + e.getMessage());
        }
    }

    @PluginMethod
    public void addTriggerListener(PluginCall call) {
        try {
            // Setup hardware trigger button listener
            uhfReader.setKeyEventCallback(new KeyEventCallback() {
                @Override
                public void onKeyDown(int keyCode) {
                    if (keyCode == KeyEvent.KEYCODE_BUTTON_L1 || 
                        keyCode == KeyEvent.KEYCODE_BUTTON_R1) {
                        // Physical trigger pressed - perform scan
                        scanAndNotify();
                    }
                }

                @Override
                public void onKeyUp(int keyCode) {
                    // Not needed for our use case
                }
            });
            
            call.resolve();
        } catch (Exception e) {
            call.reject("Failed to setup trigger listener: " + e.getMessage());
        }
    }

    private void scanAndNotify() {
        try {
            if (!isReaderPowered || uhfReader == null) {
                return;
            }

            boolean started = uhfReader.startInventoryTag();
            if (!started) return;

            UHFTAGInfo tagInfo = uhfReader.readTagFromBuffer();
            uhfReader.stopInventory();

            if (tagInfo != null) {
                String epc = tagInfo.getEPC();
                String tid = uhfReader.readData("00", 2, 0, 6, epc);

                JSObject data = new JSObject();
                data.put("epc", epc != null ? epc : "");
                data.put("tid", tid != null ? tid : "");
                
                // Notify the web layer
                notifyListeners("triggerScan", data);
            }
        } catch (Exception e) {
            if (uhfReader != null) {
                uhfReader.stopInventory();
            }
            e.printStackTrace();
        }
    }
}
