import { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'app.lovable.ab2a432cc53e48c5992ba4b1b3feee3c',
  appName: 'Chainway C72 Scanner',
  webDir: 'dist',
  server: {
    url: 'https://ab2a432c-c53e-48c5-992b-a4b1b3feee3c.lovableproject.com?forceHideBadge=true',
    cleartext: true
  },
  android: {
    buildOptions: {
      keystorePath: undefined,
      keystorePassword: undefined,
      keystoreAlias: undefined,
      keystoreAliasPassword: undefined,
      releaseType: 'APK'
    }
  }
};

export default config;
