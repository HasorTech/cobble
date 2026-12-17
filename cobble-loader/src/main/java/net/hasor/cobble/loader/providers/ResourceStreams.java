/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.loader.providers;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import net.hasor.cobble.function.EConsumer;

final class ResourceStreams {
    private ResourceStreams() {
    }

    static List<InputStream> collect(EConsumer<List<InputStream>, IOException> collector) throws IOException {
        List<InputStream> result = new ArrayList<>();
        try {
            collector.eAccept(result);
            return result;
        } catch (IOException | RuntimeException | Error failure) {
            for (InputStream stream : result) {
                try {
                    stream.close();
                } catch (IOException | RuntimeException closeError) {
                    failure.addSuppressed(closeError);
                }
            }
            throw failure;
        }
    }
}
