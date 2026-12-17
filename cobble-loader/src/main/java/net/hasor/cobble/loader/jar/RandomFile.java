/*
 * Copyright 2012-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.loader.jar;
import java.io.*;
import java.util.Objects;

/**
 * {@link RandomFile} implementation backed by a {@link RandomAccessFile}.
 * @author Phillip Webb
 * @author Andy Wilkinson
 * @since 1.0.0
 */
public class RandomFile {
    private final FileAccess fileAccess;
    private final long       offset;
    private final long       length;

    /**
     * Create a new {@link RandomFile} backed by the specified file.
     * @param file the underlying file
     * @throws IllegalArgumentException if the file is null or does not exist
     */
    public RandomFile(File file) {
        this(file, true);
    }

    RandomFile(File file, boolean openImmediately) {
        if (file == null) {
            throw new IllegalArgumentException("File must not be null");
        }
        this.fileAccess = new FileAccess(file);
        if (openImmediately) {
            this.fileAccess.openIfNecessary();
        }
        this.offset = 0L;
        this.length = file.length();
    }

    /**
     * Private constructor used to create a {@link #getSubsection(long, long) subsection}.
     * @param fileAccess provides access to the underlying file
     * @param offset the offset of the section
     * @param length the length of the section
     */
    private RandomFile(FileAccess fileAccess, long offset, long length) {
        this.fileAccess = fileAccess;
        this.offset = offset;
        this.length = length;
    }

    /**
     * Returns the underlying File.
     * @return the underlying file
     */
    public File getFile() {
        return this.fileAccess.file;
    }

    public InputStream getInputStream() throws IOException {
        return new DataInputStream();
    }

    public RandomFile getSubsection(long offset, long length) {
        Objects.checkFromIndexSize(offset, length, this.length);
        return new RandomFile(this.fileAccess, this.offset + offset, length);
    }

    public byte[] read() throws IOException {
        return read(0, this.length);
    }

    public byte[] read(long offset, long length) throws IOException {
        if (offset < 0 || offset > this.length || length < 0) {
            throw new IndexOutOfBoundsException();
        }
        if (length > this.length - offset) {
            throw new EOFException();
        }
        if (length > Integer.MAX_VALUE) {
            throw new IOException("Requested length exceeds the maximum byte array size: " + length);
        }
        byte[] bytes = new byte[(int) length];
        this.fileAccess.readFully(bytes, this.offset + offset);
        return bytes;
    }

    private int readByte(long position) throws IOException {
        if (position >= this.length) {
            return -1;
        }
        return this.fileAccess.readByte(this.offset + position);
    }

    public long getSize() {
        return this.length;
    }

    public void close() throws IOException {
        this.fileAccess.close();
    }

    // All subsections share the archive's descriptor. An outstanding entry stream
    // must not reopen it after the owning JarFile has been closed.
    void closePermanently() throws IOException {
        synchronized (this.fileAccess.monitor) {
            this.fileAccess.closed = true;
            close();
        }
    }

    boolean isPermanentlyClosed() {
        return this.fileAccess.closed;
    }

    /** {@link InputStream} implementation for the {@link RandomFile}. */
    private class DataInputStream extends InputStream {
        private long position;

        @Override
        public int read() throws IOException {
            int read = RandomFile.this.readByte(this.position);
            if (read > -1) {
                this.position++;
            }
            return read;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            Objects.checkFromIndexSize(off, len, b.length);
            if (len == 0) {
                return 0;
            }
            int cappedLen = (int) Math.min(RandomFile.this.length - this.position, len);
            if (cappedLen == 0) {
                return -1;
            }
            int read = RandomFile.this.fileAccess.read(b, RandomFile.this.offset + this.position, off, cappedLen);
            if (read > 0) {
                this.position += read;
            }
            return read;
        }

        @Override
        public long skip(long n) {
            if (n <= 0) {
                return 0;
            }
            long skipped = Math.min(RandomFile.this.length - this.position, n);
            this.position += skipped;
            return skipped;
        }
    }

    private static final class FileAccess {
        private final    Object           monitor = new Object();
        private final    File             file;
        private          RandomAccessFile randomAccessFile;
        private volatile boolean          closed;

        private FileAccess(File file) {
            this.file = file;
        }

        private void seek(long position) throws IOException {
            if (this.closed) {
                throw new IOException("zip file closed");
            }
            openIfNecessary();
            this.randomAccessFile.seek(position);
        }

        private void readFully(byte[] bytes, long position) throws IOException {
            synchronized (this.monitor) {
                seek(position);
                this.randomAccessFile.readFully(bytes);
            }
        }

        private int read(byte[] bytes, long position, int offset, int length) throws IOException {
            synchronized (this.monitor) {
                seek(position);
                return this.randomAccessFile.read(bytes, offset, length);
            }
        }

        private void openIfNecessary() {
            if (this.randomAccessFile == null) {
                try {
                    this.randomAccessFile = new RandomAccessFile(this.file, "r");
                } catch (FileNotFoundException ex) {
                    throw new IllegalArgumentException(String.format("File %s must exist", this.file.getAbsolutePath()));
                }
            }
        }

        private void close() throws IOException {
            synchronized (this.monitor) {
                if (this.randomAccessFile != null) {
                    this.randomAccessFile.close();
                    this.randomAccessFile = null;
                }
            }
        }

        private int readByte(long position) throws IOException {
            synchronized (this.monitor) {
                seek(position);
                return this.randomAccessFile.read();
            }
        }
    }
}
