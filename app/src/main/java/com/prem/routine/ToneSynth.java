package com.prem.routine;

import android.content.Context;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/* loaded from: classes.dex */
public final class ToneSynth {
    static final int COUNT = 50;
    private static final double DUR = 2.0d;
    private static final int SR = 22050;
    private static final String[] WAVES = {"Soft", "Round", "Bright", "Buzzy", "Glass"};
    private static final String[] PATTERNS = {"Pulse", "Beep", "Double", "Arp", "Siren"};
    private static final String[] OCTAVES = {"", "High"};

    private ToneSynth() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String name(int i) {
        int i2 = i % 5;
        int i3 = (i / 5) % 5;
        int i4 = i / 25;
        return WAVES[i2] + " " + PATTERNS[i3] + (i4 == 0 ? "" : " " + OCTAVES[i4]);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static File file(Context context, int i) {
        int max = Math.max(0, Math.min(49, i));
        File file = new File(context.getCacheDir(), "tone_" + max + ".wav");
        if (file.exists() && file.length() > 1000) {
            return file;
        }
        try {
            write(file, render(max));
            return file;
        } catch (IOException e) {
            return null;
        }
    }

    private static double wave(int i, double d) {
        double d2 = d % 6.283185307179586d;
        switch (i) {
            case 0:
                return (Math.sin(d2) * 0.7d) + (Math.sin(d2 * DUR) * 0.18d);
            case 1:
                return Math.tanh(Math.sin(d2) * 1.6d) * 0.8d;
            case 2:
                return ((Math.sin(d2) > 0.0d ? 1 : -1) * 0.45d) + (Math.sin(d2) * 0.2d);
            case 3:
                return ((d2 / 3.141592653589793d) - 1.0d) * 0.7d;
            default:
                return (Math.sin(3.0d * d2) * 0.45d) + (Math.sin(d2 * 7.0d) * 0.2d);
        }
    }

    private static byte[] render(int i) {
        double sin;
        double d;
        int i2 = i % 5;
        int i3 = (i / 5) % 5;
        double d2 = (i / 25 == 0 ? 1.0d : 1.6d) * 392.0d;
        byte[] bArr = new byte[88200];
        int i4 = 0;
        int[] iArr = {0, 4, 7, 12};
        double d3 = 0.0d;
        while (i4 < 44100) {
            double d4 = i4 / 22050.0d;
            switch (i3) {
                case 0:
                    sin = (Math.sin(9.42477796076938d * d4) * 0.45d) + 0.55d;
                    d = d2;
                    break;
                case 1:
                    sin = d4 % 0.5d < 0.25d ? 1.0d : 0.0d;
                    d = d2;
                    break;
                case 2:
                    double d5 = d4 % 0.8d;
                    sin = (d5 < 0.11d || (d5 > 0.21d && d5 < 0.32d)) ? 1.0d : 0.0d;
                    d = d2;
                    break;
                case 3:
                    d = Math.pow(DUR, iArr[((int) ((d4 / DUR) * 4.0d)) % 4] / 12.0d) * d2;
                    double d6 = ((4.0d * d4) / DUR) % 1.0d;
                    sin = d6 < 0.75d ? 1.0d - (d6 * 0.5d) : (1.0d - d6) * 1.6d;
                    break;
                default:
                    d = ((((Math.sin(3.141592653589793d * d4) * 0.5d) + 0.5d) * 0.55d) + 1.0d) * d2;
                    sin = 1.0d;
                    break;
            }
            double d7 = d4 < 0.012d ? d4 / 0.012d : 1.0d;
            if (d4 > 1.98d) {
                d7 = Math.max(0.0d, (DUR - d4) / 0.02d);
            }
            double d8 = d3 + ((d * 6.283185307179586d) / 22050.0d);
            double wave = wave(i2, d8) * sin * d7 * 0.85d;
            if (wave > 1.0d) {
                wave = 1.0d;
            }
            if (wave < -1.0d) {
                wave = -1.0d;
            }
            short s = (short) (wave * 32000.0d);
            int i5 = i4 * 2;
            bArr[i5] = (byte) (s & 255);
            bArr[i5 + 1] = (byte) ((s >> 8) & 255);
            i4++;
            d3 = d8;
        }
        return bArr;
    }

    private static void write(File file, byte[] bArr) throws IOException {
        int length = bArr.length;
        int i = length + 36;
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        try {
            fileOutputStream.write(new byte[]{82, 73, 70, 70});
            writeInt(fileOutputStream, i);
            fileOutputStream.write(new byte[]{87, 65, 86, 69});
            fileOutputStream.write(new byte[]{102, 109, 116, 32});
            writeInt(fileOutputStream, 16);
            writeShort(fileOutputStream, 1);
            writeShort(fileOutputStream, 1);
            writeInt(fileOutputStream, SR);
            writeInt(fileOutputStream, 44100);
            writeShort(fileOutputStream, 2);
            writeShort(fileOutputStream, 16);
            fileOutputStream.write(new byte[]{100, 97, 116, 97});
            writeInt(fileOutputStream, length);
            fileOutputStream.write(bArr);
        } finally {
            fileOutputStream.close();
        }
    }

    private static void writeInt(OutputStream outputStream, int i) throws IOException {
        outputStream.write(i & 255);
        outputStream.write((i >> 8) & 255);
        outputStream.write((i >> 16) & 255);
        outputStream.write((i >> 24) & 255);
    }

    private static void writeShort(OutputStream outputStream, int i) throws IOException {
        outputStream.write(i & 255);
        outputStream.write((i >> 8) & 255);
    }
}
