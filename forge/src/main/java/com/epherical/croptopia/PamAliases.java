package com.epherical.croptopia;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Anciens ids de Pam's HarvestCraft 2 (jamais porté après 1.20) vers leur équivalent : sans eux, les jardins et les fruits
 * des cartes 1.20.1, et les objets rangés, disparaîtraient au chargement. Table : {@code data/croptopia/compat/pamhc2.txt}.
 */
final class PamAliases {

    private static final String TABLE = "/data/croptopia/compat/pamhc2.txt";

    private PamAliases() {}

    /** @param kind {@code b} pour les blocs, {@code i} pour les objets */
    static void add(Registry<?> registry, String kind) {
        try (var in = new BufferedReader(new InputStreamReader(PamAliases.class.getResourceAsStream(TABLE), StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null; ) {
                String[] p = line.split(" ");
                if (p.length == 3 && p[0].equals(kind)) registry.addAlias(Identifier.parse(p[1]), Identifier.parse(p[2]));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
