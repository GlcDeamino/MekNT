package mc.mod.meknt.base;

import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

public class Supply {
    public static LongSupplier const_long(long val) {
        return new LongSupplier() {
            @Override 
            public long getAsLong() {
                return val;
            }
        };
    }

    public static IntSupplier const_int(int val) {
        return new IntSupplier() {
            @Override 
            public int getAsInt() {
                return val;
            }
        };
    }

    public static <T> Supplier<T> null_s() {
        return new Supplier<T>() {
            @Override
            public T get() {
                return null;
            }
        };
    }
}
