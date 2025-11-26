package app.lovable.ab2a432cc53e48c5992ba4b1b3feee3c;

import android.util.Log;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.JSObject;
import com.getcapacitor.JSArray;

import com.rscja.deviceapi.RFIDWithUHFUART;
import com.rscja.deviceapi.entity.UHFTAGInfo;
import com.rscja.deviceapi.interfaces.IUHFInventoryCallback;

@CapacitorPlugin(name = "ChainwayUHF")
public class ChainwayUHFPlugin extends Plugin {

    private static final String TAG = "ChainwayUHFPlugin";
    private RFIDWithUHFUART uhfReader = null;
    private boolean isScanning = false;

    @PluginMethod
    public void initialize(PluginCall call) {
        try {
            if (uhfReader == null) {
                uhfReader = RFIDWithUHFUART.getInstance();
            }

            if (uhfReader != null) {
                boolean initResult = uhfReader.init(getContext());

                if (initResult) {
                    // Set default power (range 0-30, typically 26-30 for good performance)
                    uhfReader.setPower(26);

                    // Set inventory callback
                    uhfReader.setInventoryCallback(new IUHFInventoryCallback() {
                        @Override
                        public void callback(UHFTAGInfo tagInfo) {
                            if (tagInfo != null) {
                                notifyTagRead(tagInfo);
                            }
                        }
                    });

                    JSObject ret = new JSObject();
                    ret.put("success", true);
                    ret.put("message", "UHF Scanner initialized successfully");
                    ret.put("version", uhfReader.getVersion());
                    call.resolve(ret);
                } else {
                    call.reject("Failed to initialize UHF reader");
                }
            } else {
                call.reject("Failed to get UHF reader instance");
            }
        } catch (Exception e) {
            Log.e(TAG, "Initialize error: " + e.getMessage(), e);
            call.reject("Failed to initialize: " + e.getMessage());
        }
    }

    @PluginMethod
    public void startScan(PluginCall call) {
        try {
            if (uhfReader == null) {
                call.reject("UHF reader not initialized. Call initialize() first.");
                return;
            }

            if (isScanning) {
                JSObject ret = new JSObject();
                ret.put("success", true);
                ret.put("message", "Already scanning");
                call.resolve(ret);
                return;
            }

            boolean started = uhfReader.startInventoryTag();

            if (started) {
                isScanning = true;
                JSObject ret = new JSObject();
                ret.put("success", true);
                ret.put("message", "Scan started");
                call.resolve(ret);
            } else {
                call.reject("Failed to start scanning");
            }
        } catch (Exception e) {
            Log.e(TAG, "Start scan error: " + e.getMessage(), e);
            call.reject("Failed to start scan: " + e.getMessage());
        }
    }

    @PluginMethod
    public void stopScan(PluginCall call) {
        try {
            if (uhfReader == null) {
                call.reject("UHF reader not initialized");
                return;
            }

            if (!isScanning) {
                JSObject ret = new JSObject();
                ret.put("success", true);
                ret.put("message", "Not currently scanning");
                call.resolve(ret);
                return;
            }

            boolean stopped = uhfReader.stopInventory();
            isScanning = false;

            JSObject ret = new JSObject();
            ret.put("success", true);
            ret.put("message", stopped ? "Scan stopped" : "Stop command sent");
            call.resolve(ret);
        } catch (Exception e) {
            Log.e(TAG, "Stop scan error: " + e.getMessage(), e);
            call.reject("Failed to stop scan: " + e.getMessage());
        }
    }

    @PluginMethod
    public void readSingleTag(PluginCall call) {
        try {
            if (uhfReader == null) {
                call.reject("UHF reader not initialized");
                return;
            }

            UHFTAGInfo tagInfo = uhfReader.inventorySingleTag();

            if (tagInfo != null) {
                JSObject ret = new JSObject();
                ret.put("success", true);
                ret.put("epc", tagInfo.getEPC());
                ret.put("rssi", tagInfo.getRssi());
                ret.put("tid", tagInfo.getTid());
                ret.put("count", tagInfo.getCount());
                call.resolve(ret);
            } else {
                call.reject("No tag found");
            }
        } catch (Exception e) {
            Log.e(TAG, "Read tag error: " + e.getMessage(), e);
            call.reject("Failed to read tag: " + e.getMessage());
        }
    }

    @PluginMethod
    public void setPower(PluginCall call) {
        try {
            if (uhfReader == null) {
                call.reject("UHF reader not initialized");
                return;
            }

            Integer power = call.getInt("power");
            if (power == null) {
                call.reject("Power level is required");
                return;
            }

            if (power < 0 || power > 30) {
                call.reject("Power must be between 0 and 30");
                return;
            }

            boolean result = uhfReader.setPower(power);

            if (result) {
                JSObject ret = new JSObject();
                ret.put("success", true);
                ret.put("power", power);
                call.resolve(ret);
            } else {
                call.reject("Failed to set power");
            }
        } catch (Exception e) {
            Log.e(TAG, "Set power error: " + e.getMessage(), e);
            call.reject("Failed to set power: " + e.getMessage());
        }
    }

    @PluginMethod
    public void getPower(PluginCall call) {
        try {
            if (uhfReader == null) {
                call.reject("UHF reader not initialized");
                return;
            }

            int power = uhfReader.getPower();

            JSObject ret = new JSObject();
            ret.put("success", true);
            ret.put("power", power);
            call.resolve(ret);
        } catch (Exception e) {
            Log.e(TAG, "Get power error: " + e.getMessage(), e);
            call.reject("Failed to get power: " + e.getMessage());
        }
    }

    @PluginMethod
    public void free(PluginCall call) {
        try {
            if (uhfReader != null) {
                if (isScanning) {
                    uhfReader.stopInventory();
                    isScanning = false;
                }
                uhfReader.free();
                uhfReader = null;
            }

            JSObject ret = new JSObject();
            ret.put("success", true);
            ret.put("message", "UHF reader freed");
            call.resolve(ret);
        } catch (Exception e) {
            Log.e(TAG, "Free error: " + e.getMessage(), e);
            call.reject("Failed to free reader: " + e.getMessage());
        }
    }

    private void notifyTagRead(UHFTAGInfo tagInfo) {
        JSObject tagData = new JSObject();
        tagData.put("epc", tagInfo.getEPC());
        tagData.put("rssi", tagInfo.getRssi());
        tagData.put("tid", tagInfo.getTid());
        tagData.put("count", tagInfo.getCount());
        tagData.put("ant", tagInfo.getAnt());

        notifyListeners("tagRead", tagData);
    }

    @Override
    protected void handleOnDestroy() {
        if (uhfReader != null) {
            try {
                if (isScanning) {
                    uhfReader.stopInventory();
                }
                uhfReader.free();
            } catch (Exception e) {
                Log.e(TAG, "Error in onDestroy: " + e.getMessage(), e);
            }
        }
    }
}
