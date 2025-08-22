package jpountz;

import java.io.IOException;

public class BitUnpacker {

    private final IntReader in;

    public BitUnpacker(IntReader in) {
        this.in = in;
    }

    public void splitInts(
            int count, int[] b, int bShift, int dec, int bMask, int[] c, int cIndex, int cMask)
            throws IOException {
        in.readInts(c, cIndex, count);
        final int maxIter = (bShift - 1) / dec;

        // Process each shift level across all elements (better for vectorization)
        for (int j = 0; j <= maxIter; ++j) {
            final int shift = bShift - j * dec;
            final int bOffset = count * j;
            // Vectorizable loop: contiguous memory access with simple operations
            for (int i = 0; i < count; ++i) {
                b[bOffset + i] = (c[cIndex + i] >>> shift) & bMask;
            }
        }

        // Apply mask to c array (vectorizable)
        for (int i = 0; i < count; ++i) {
            c[cIndex + i] &= cMask;
        }
    }

    /**
     * Unpacks packed ints from {@code c} into {@code b}, with SWAR fast-paths
     * for common widths (8/4/2/1).
     */
    public void splitInts_handroll(
            int count, int[] b, int bShift, int dec, int bMask,
            int[] c, int cIndex, int cMask) throws IOException {

        // read packed words into c[]
        in.readInts(c, cIndex, count);

        // ---------- fast paths ----------
        if (dec == 8 && bShift == 31) { // 32-bit -> 4x8-bit
            expand8(c, cIndex, b);
            return;
        }
        if (dec == 4 && bShift == 15) { // 32-bit -> 8x4-bit
            expand4(c, cIndex, b);
            return;
        }
        if (dec == 2 && bShift == 7) {  // 32-bit -> 16x2-bit
            expand2(c, cIndex, b);
            return;
        }
        if (dec == 1 && bShift == 3) {  // 32-bit -> 32x1-bit
            expand1(c, cIndex, b);
            return;
        }

        // ---------- generic scalar fallback ----------
        int maxIter = (bShift - 1) / dec;
        for (int i = 0; i < count; ++i) {
            int word = c[cIndex + i];
            for (int j = 0; j <= maxIter; ++j) {
                b[count * j + i] = (word >>> (bShift - j * dec)) & bMask;
            }
            c[cIndex + i] &= cMask;
        }
    }

    // ---------- SWAR helpers ----------

    /** 32-bit word -> 4 bytes (8-bit each) */
    private static void expand8(int[] src, int off, int[] dst) {
        for (int i = 0; i < 32; i++) {
            int w = src[off + i];
            dst[i]      = (w >>> 24) & 0xFF;
            dst[32 + i] = (w >>> 16) & 0xFF;
            dst[64 + i] = (w >>>  8) & 0xFF;
            dst[96 + i] =  w         & 0xFF;
        }
    }

    /** 32-bit word -> 8 nibbles (4-bit each) */
    private static void expand4(int[] src, int off, int[] dst) {
        for (int i = 0; i < 32; i++) {
            int w = src[off + i];
            dst[0*32 + i] = (w >>> 28) & 0xF;
            dst[1*32 + i] = (w >>> 24) & 0xF;
            dst[2*32 + i] = (w >>> 20) & 0xF;
            dst[3*32 + i] = (w >>> 16) & 0xF;
            dst[4*32 + i] = (w >>> 12) & 0xF;
            dst[5*32 + i] = (w >>>  8) & 0xF;
            dst[6*32 + i] = (w >>>  4) & 0xF;
            dst[7*32 + i] =  w         & 0xF;
        }
    }

    /** 32-bit word -> 16 two-bit values */
    private static void expand2(int[] src, int off, int[] dst) {
        for (int i = 0; i < 32; i++) {
            int w = src[off + i];
            for (int j = 0; j < 16; j++) {
                dst[j*32 + i] = (w >>> (30 - 2*j)) & 0x3;
            }
        }
    }

    /** 32-bit word -> 32 one-bit values */
    private static void expand1(int[] src, int off, int[] dst) {
        for (int i = 0; i < 32; i++) {
            int w = src[off + i];
            for (int j = 0; j < 32; j++) {
                dst[j*32 + i] = (w >>> (31 - j)) & 0x1;
            }
        }
    }

    // ---------- IntReader ----------
    public interface IntReader {
        void readInts(int[] buffer, int offset, int len) throws IOException;
    }
}
