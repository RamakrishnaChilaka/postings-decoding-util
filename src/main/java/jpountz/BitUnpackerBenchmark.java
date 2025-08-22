package jpountz;

import org.openjdk.jmh.annotations.*;

import java.io.IOException;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Thread)
public class BitUnpackerBenchmark {

    @Param({"1", "2", "4", "8"}) // common widths
    int dec;

    @Param({"32", "1024"}) // sizes
    int count;

    int[] packed;
    int[] unpacked;
    int bShift;
    int bMask;
    int cMask;

    BitUnpacker baselineOptimized; // has expandX
    BitUnpackerBaseline genericBaseline;

    @Setup(Level.Iteration)
    public void setup() {
        Random rnd = new Random(42);
        packed = new int[count];
        for (int i = 0; i < count; i++) {
            packed[i] = rnd.nextInt();
        }
        unpacked = new int[count * (32 / dec)];

        bMask  = (1 << dec) - 1;
        bShift = 32 - dec;
        cMask  = ~0;

        BitUnpacker.IntReader reader = (buffer, offset, len) ->
                System.arraycopy(packed, 0, buffer, offset, len);
        BitUnpackerBaseline.IntReader readerBaseline = (buffer, offset, len) ->
                System.arraycopy(packed, 0, buffer, offset, len);

        baselineOptimized = new BitUnpacker(reader);
        genericBaseline   = new BitUnpackerBaseline(readerBaseline);
    }

    @Benchmark
    public void baselineScalar() throws IOException {
        genericBaseline.splitInts(count, unpacked, bShift, dec, bMask, new int[count], 0, cMask);
    }

    @Benchmark
    public void optimizedWithFastPath() throws IOException {
        baselineOptimized.splitInts(count, unpacked, bShift, dec, bMask, new int[count], 0, cMask);
    }
}

