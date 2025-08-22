See https://en.algorithmica.org/hpc/algorithms/prefix/ for a good reference on computing prefix sums using SIMD. SIMD is supposed to make prefix sums multiple times faster, but this isn't the case currently with Java's Panama vector API.

To run benchmarks:

$ mvn clean package

$ java -jar target/benchmarks.jar

To see the produced assembly:

$ java -jar target/benchmarks.jar -prof perfasm

```
Benchmark                                   (count)  (dec)   Mode  Cnt      Score     Error   Units
BitUnpackerBenchmark.baselineScalar              32      1  thrpt   25   1667.831 _   5.508  ops/ms
BitUnpackerBenchmark.baselineScalar              32      2  thrpt   25   3007.441 _  54.965  ops/ms
BitUnpackerBenchmark.baselineScalar              32      4  thrpt   25   5837.677 _  50.676  ops/ms
BitUnpackerBenchmark.baselineScalar              32      8  thrpt   25  10565.109 _ 133.238  ops/ms
BitUnpackerBenchmark.baselineScalar            1024      1  thrpt   25     13.448 _   0.036  ops/ms
BitUnpackerBenchmark.baselineScalar            1024      2  thrpt   25     25.123 _   0.024  ops/ms
BitUnpackerBenchmark.baselineScalar            1024      4  thrpt   25    210.144 _   2.174  ops/ms
BitUnpackerBenchmark.baselineScalar            1024      8  thrpt   25    379.248 _   9.067  ops/ms
BitUnpackerBenchmark.optimizedWithFastPath       32      1  thrpt   25   3265.182 _  10.690  ops/ms
BitUnpackerBenchmark.optimizedWithFastPath       32      2  thrpt   25   6507.689 _  19.246  ops/ms
BitUnpackerBenchmark.optimizedWithFastPath       32      4  thrpt   25  12516.050 _  72.828  ops/ms
BitUnpackerBenchmark.optimizedWithFastPath       32      8  thrpt   25  25706.735 _ 105.216  ops/ms
BitUnpackerBenchmark.optimizedWithFastPath     1024      1  thrpt   25    132.753 _   0.223  ops/ms
BitUnpackerBenchmark.optimizedWithFastPath     1024      2  thrpt   25    293.396 _   0.527  ops/ms
BitUnpackerBenchmark.optimizedWithFastPath     1024      4  thrpt   25    597.617 _  32.484  ops/ms
BitUnpackerBenchmark.optimizedWithFastPath     1024      8  thrpt   25   1202.047 _  38.059  ops/ms
```


