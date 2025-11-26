package app.lovable.ab2a432cc53e48c5992ba4b1b3feee3c;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(android.os.Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        registerPlugin(ChainwayUHFPlugin.class);
    }
}
