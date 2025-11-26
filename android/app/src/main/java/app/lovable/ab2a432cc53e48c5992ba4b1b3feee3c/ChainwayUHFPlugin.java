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
    private static final int MAX_LOGS = 500;
    private static final java.util.List<String> inAppLogs = new java.util.ArrayList<>();

    public ChainwayUHFPlugin() {
        super();
        addLog("INFO", "ChainwayUHFPlugin instance created - plugin loaded successfully");
        addLog("INFO", "Logging system is working");
    }

    private void addLog(String level, String message) {
        String timestamp = new java.text.SimpleDateFormat("HH:mm:ss.SSS", java.util.Locale.US).format(new java.util.Date());
        String logEntry = String.format("[%s] %s: %s", timestamp, level, message);

        synchronized (inAppLogs) {
            inAppLogs.add(logEntry);
            if (inAppLogs.size() > MAX_LOGS) {
                inAppLogs.remove(0);
            }
        }

        // Also log to Android logcat
        if ("ERROR".equals(level)) {
            Log.e(TAG, message);
        } else if ("WARN".equals(level)) {
            Log.w(TAG, message);
        } else {
            Log.d(TAG, message);
        }
    }

    @PluginMethod
    public void initialize(PluginCall call) {
        try {
            addLog("INFO", "Starting UHF reader initialization...");

            if (uhfReader == null) {
                addLog("INFO", "Getting RFIDWithUHFUART instance...");
                uhfReader = RFIDWithUHFUART.getInstance();
            }

            if (uhfReader == null) {
                String error = "Failed to get UHF reader instance - SDK may not be compatible with this device";
                addLog("ERROR", error);
                call.reject(error);
                return;
            }

            addLog("INFO", "Initializing UHF reader with context...");
            boolean initResult = uhfReader.init(getContext());

            addLog("INFO", "Init result: " + initResult);

            if (initResult) {
                // Get error code if available
                int errCode = uhfReader.getErrCode();
                addLog("INFO", "UHF reader error code: " + errCode);

                // Set default power (range 0-30, typically 26-30 for good performance)
                boolean powerSet = uhfReader.setPower(26);
                addLog("INFO", "Power set result: " + powerSet);

                // Set inventory callback
                uhfReader.setInventoryCallback(new IUHFInventoryCallback() {
                    @Override
                    public void callback(UHFTAGInfo tagInfo) {
                        if (tagInfo != null) {
                            notifyTagRead(tagInfo);
                        }
                    }
                });

                String version = uhfReader.getVersion();
                addLog("INFO", "UHF reader version: " + version);

                JSObject ret = new JSObject();
                ret.put("success", true);
                ret.put("message", "UHF Scanner initialized successfully");
                ret.put("version", version);
                ret.put("errorCode", errCode);
                call.resolve(ret);
            } else {
                int errCode = uhfReader.getErrCode();
                String error = "Failed to initialize UHF reader - Error code: " + errCode +
                             ". Possible causes: 1) Device not supported 2) Permissions missing 3) Hardware not available";
                addLog("ERROR", error);

                JSObject ret = new JSObject();
                ret.put("success", false);
                ret.put("errorCode", errCode);
                ret.put("message", error);
                call.reject(error, ret.toString());
            }
        } catch (Exception e) {
            String error = "Initialize exception: " + e.getClass().getName() + " - " + e.getMessage();
            addLog("ERROR", error);
            addLog("ERROR", "Stack trace: " + android.util.Log.getStackTraceString(e));

            JSObject ret = new JSObject();
            ret.put("success", false);
            ret.put("exception", e.getClass().getName());
            ret.put("message", e.getMessage());
            call.reject(error, ret.toString());
        }
    }

    @PluginMethod
    public void getLogs(PluginCall call) {
        Log.d(TAG, "getLogs called - returning " + inAppLogs.size() + " log entries");

        JSObject ret = new JSObject();
        JSArray logsArray = new JSArray();

        synchronized (inAppLogs) {
            for (String log : inAppLogs) {
                logsArray.put(log);
            }
        }

        ret.put("logs", logsArray);
        addLog("INFO", "getLogs method executed, returning " + inAppLogs.size() + " logs");
        call.resolve(ret);
    }

    @PluginMethod
    public void clearLogs(PluginCall call) {
        synchronized (inAppLogs) {
            inAppLogs.clear();
        }
        addLog("INFO", "Logs cleared");
        JSObject ret = new JSObject();
        ret.put("success", true);
        call.resolve(ret);
    }

    @PluginMethod
    public void startScan(PluginCall call) {
        try {
            addLog("INFO", "startScan called");

            if (uhfReader == null) {
                addLog("ERROR", "UHF reader not initialized");
                call.reject("UHF reader not initialized. Call initialize() first.");
                return;
            }

            if (isScanning) {
                addLog("INFO", "Already scanning");
                JSObject ret = new JSObject();
                ret.put("success", true);
                ret.put("message", "Already scanning");
                call.resolve(ret);
                return;
            }

            boolean started = uhfReader.startInventoryTag();
            addLog("INFO", "startInventoryTag result: " + started);

            if (started) {
                isScanning = true;
                addLog("INFO", "Scan started successfully");
                JSObject ret = new JSObject();
                ret.put("success", true);
                ret.put("message", "Scan started");
                call.resolve(ret);
            } else {
                addLog("ERROR", "Failed to start scanning");
                call.reject("Failed to start scanning");
            }
        } catch (Exception e) {
            String error = "Start scan error: " + e.getMessage();
            addLog("ERROR", error);
            addLog("ERROR", "Stack trace: " + android.util.Log.getStackTraceString(e));
            Log.e(TAG, error, e);
            call.reject("Failed to start scan: " + e.getMessage());
        }
    }

    @PluginMethod
    public void stopScan(PluginCall call) {
        try {
            addLog("INFO", "stopScan called");

            if (uhfReader == null) {
                addLog("ERROR", "UHF reader not initialized");
                call.reject("UHF reader not initialized");
                return;
            }

            if (!isScanning) {
                addLog("INFO", "Not currently scanning");
                JSObject ret = new JSObject();
                ret.put("success", true);
                ret.put("message", "Not currently scanning");
                call.resolve(ret);
                return;
            }

            boolean stopped = uhfReader.stopInventory();
            isScanning = false;
            addLog("INFO", "stopInventory result: " + stopped);

            JSObject ret = new JSObject();
            ret.put("success", true);
            ret.put("message", stopped ? "Scan stopped" : "Stop command sent");
            call.resolve(ret);
        } catch (Exception e) {
            String error = "Stop scan error: " + e.getMessage();
            addLog("ERROR", error);
            addLog("ERROR", "Stack trace: " + android.util.Log.getStackTraceString(e));
            Log.e(TAG, error, e);
            call.reject("Failed to stop scan: " + e.getMessage());
        }
    }

    @PluginMethod
    public void readSingleTag(PluginCall call) {
        try {
            addLog("INFO", "readSingleTag called");

            if (uhfReader == null) {
                addLog("ERROR", "UHF reader not initialized");
                call.reject("UHF reader not initialized");
                return;
            }

            UHFTAGInfo tagInfo = uhfReader.inventorySingleTag();

            if (tagInfo != null) {
                addLog("INFO", "Tag read: EPC=" + tagInfo.getEPC() + ", RSSI=" + tagInfo.getRssi());
                JSObject ret = new JSObject();
                ret.put("success", true);
                ret.put("epc", tagInfo.getEPC());
                ret.put("rssi", tagInfo.getRssi());
                ret.put("tid", tagInfo.getTid());
                ret.put("count", tagInfo.getCount());
                call.resolve(ret);
            } else {
                addLog("WARN", "No tag found");
                call.reject("No tag found");
            }
        } catch (Exception e) {
            String error = "Read tag error: " + e.getMessage();
            addLog("ERROR", error);
            addLog("ERROR", "Stack trace: " + android.util.Log.getStackTraceString(e));
            Log.e(TAG, error, e);
            call.reject("Failed to read tag: " + e.getMessage());
        }
    }

    @PluginMethod
    public void setPower(PluginCall call) {
        try {
            addLog("INFO", "setPower called");

            if (uhfReader == null) {
                addLog("ERROR", "UHF reader not initialized");
                call.reject("UHF reader not initialized");
                return;
            }

            Integer power = call.getInt("power");
            if (power == null) {
                addLog("ERROR", "Power level is required");
                call.reject("Power level is required");
                return;
            }

            if (power < 0 || power > 30) {
                addLog("ERROR", "Power must be between 0 and 30, got: " + power);
                call.reject("Power must be between 0 and 30");
                return;
            }

            boolean result = uhfReader.setPower(power);
            addLog("INFO", "setPower(" + power + ") result: " + result);

            if (result) {
                JSObject ret = new JSObject();
                ret.put("success", true);
                ret.put("power", power);
                call.resolve(ret);
            } else {
                addLog("ERROR", "Failed to set power");
                call.reject("Failed to set power");
            }
        } catch (Exception e) {
            String error = "Set power error: " + e.getMessage();
            addLog("ERROR", error);
            addLog("ERROR", "Stack trace: " + android.util.Log.getStackTraceString(e));
            Log.e(TAG, error, e);
            call.reject("Failed to set power: " + e.getMessage());
        }
    }

    @PluginMethod
    public void getPower(PluginCall call) {
        try {
            addLog("INFO", "getPower called");

            if (uhfReader == null) {
                addLog("ERROR", "UHF reader not initialized");
                call.reject("UHF reader not initialized");
                return;
            }

            int power = uhfReader.getPower();
            addLog("INFO", "Current power: " + power);

            JSObject ret = new JSObject();
            ret.put("success", true);
            ret.put("power", power);
            call.resolve(ret);
        } catch (Exception e) {
            String error = "Get power error: " + e.getMessage();
            addLog("ERROR", error);
            addLog("ERROR", "Stack trace: " + android.util.Log.getStackTraceString(e));
            Log.e(TAG, error, e);
            call.reject("Failed to get power: " + e.getMessage());
        }
    }

    @PluginMethod
    public void free(PluginCall call) {
        try {
            addLog("INFO", "free called");

            if (uhfReader != null) {
                if (isScanning) {
                    addLog("INFO", "Stopping scan before freeing");
                    uhfReader.stopInventory();
                    isScanning = false;
                }
                uhfReader.free();
                uhfReader = null;
                addLog("INFO", "UHF reader freed successfully");
            } else {
                addLog("INFO", "UHF reader was already null");
            }

            JSObject ret = new JSObject();
            ret.put("success", true);
            ret.put("message", "UHF reader freed");
            call.resolve(ret);
        } catch (Exception e) {
            String error = "Free error: " + e.getMessage();
            addLog("ERROR", error);
            addLog("ERROR", "Stack trace: " + android.util.Log.getStackTraceString(e));
            Log.e(TAG, error, e);
            call.reject("Failed to free reader: " + e.getMessage());
        }
    }

    private void notifyTagRead(UHFTAGInfo tagInfo) {
        addLog("INFO", "Tag detected: EPC=" + tagInfo.getEPC() + ", RSSI=" + tagInfo.getRssi() + ", ANT=" + tagInfo.getAnt());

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
        addLog("INFO", "handleOnDestroy called");

        if (uhfReader != null) {
            try {
                if (isScanning) {
                    addLog("INFO", "Stopping scan in onDestroy");
                    uhfReader.stopInventory();
                }
                addLog("INFO", "Freeing UHF reader in onDestroy");
                uhfReader.free();
            } catch (Exception e) {
                String error = "Error in onDestroy: " + e.getMessage();
                addLog("ERROR", error);
                Log.e(TAG, error, e);
            }
        }
    }
}
