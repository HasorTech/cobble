/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.loader.jar;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class RandomFileTests {
    @TempDir
    Path directory;
    private RandomFile file;

    @AfterEach
    void closeFile() throws IOException {
        if (this.file != null) {
            this.file.close();
        }
    }

    private RandomFile openFile() throws IOException {
        Path path = Files.write(this.directory.resolve("data.bin"), new byte[] { 1, 2, 3 });
        this.file = new RandomFile(path.toFile());
        return this.file;
    }

    @Test
    void subsectionReadsStayWithinTheirBounds() throws IOException {
        RandomFile section = openFile().getSubsection(1, 2);
        assertArrayEquals(new byte[] { 2, 3 }, section.read());
        assertArrayEquals(new byte[0], section.read(2, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> section.read(-1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> section.read(0, -1));
        assertThrows(EOFException.class, () -> section.read(1, Long.MAX_VALUE));
    }

    @Test
    void overflowingSubsectionIsRejected() throws IOException {
        RandomFile data = openFile();
        assertThrows(IndexOutOfBoundsException.class, () -> data.getSubsection(1, Long.MAX_VALUE));
    }

    @Test
    void exactReadFailsWhenTheFileIsTruncated() throws IOException {
        RandomFile data = openFile();
        Files.write(data.getFile().toPath(), new byte[] { 1 });
        assertThrows(EOFException.class, data::read);
    }

    @Test
    void bulkReadDoesNotRewindOnEarlyEof() throws IOException {
        RandomFile data = openFile();
        Files.write(data.getFile().toPath(), new byte[] { 1 });
        try (InputStream stream = data.getInputStream()) {
            byte[] buffer = new byte[3];
            assertEquals(1, stream.read(buffer));
            assertEquals(-1, stream.read(buffer));
            assertEquals(-1, stream.read(buffer));
            assertEquals(-1, stream.read());
        }
    }

    @Test
    void streamValidatesBufferRangeBeforeLimitingTheRead() throws IOException {
        try (InputStream stream = openFile().getSubsection(1, 1).getInputStream()) {
            byte[] buffer = new byte[2];
            assertThrows(IndexOutOfBoundsException.class, () -> stream.read(buffer, 1, 2));
            assertThrows(IndexOutOfBoundsException.class, () -> stream.read(buffer, 0, -1));
            assertEquals(2, stream.read());
            assertEquals(0, stream.read(buffer, 2, 0));
            assertThrows(IndexOutOfBoundsException.class, () -> stream.read(buffer, 3, 0));
        }
    }

    @Test
    void streamCanSkipPastTwoGiB() throws IOException {
        Path path = this.directory.resolve("sparse.bin");
        long offset = Integer.MAX_VALUE + 1L;
        try (FileChannel channel = FileChannel.open(path, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE, StandardOpenOption.SPARSE)) {
            channel.position(offset);
            channel.write(ByteBuffer.wrap(new byte[] { 42, 43 }));
        }
        this.file = new RandomFile(path.toFile());
        try (InputStream stream = this.file.getInputStream()) {
            assertEquals(offset, stream.skip(offset));
            assertEquals(42, stream.read());
            assertEquals(1, stream.skip(Long.MAX_VALUE));
            assertEquals(-1, stream.read());
        }
        assertThrows(IOException.class, this.file::read);
    }
}
