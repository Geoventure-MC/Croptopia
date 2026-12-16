package com.epherical.croptopia.util;


import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

public interface RegisterFunction<T> {
    T register(Identifier id, Supplier<T> object);
}
