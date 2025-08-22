package jpountz;

import java.io.IOException;

public class BitUnpackerBaseline {
    private final IntReader in;

    public BitUnpackerBaseline(IntReader in) {
        this.in = in;
    }

    public void splitInts(int count, int[] b, int bShift, int dec, int bMask,
                          int[] c, int cIndex, int cMask) throws IOException {

        in.readInts(c, cIndex, count);

        int maxIter = (bShift - 1) / dec;
        for (int i = 0; i < count; ++i) {
            int word = c[cIndex + i];
            for (int j = 0; j <= maxIter; ++j) {
                b[count * j + i] = (word >>> (bShift - j * dec)) & bMask;
            }
            c[cIndex + i] &= cMask;
        }
    }

    public interface IntReader {
        void readInts(int[] buffer, int offset, int len) throws IOException;
    }
}

