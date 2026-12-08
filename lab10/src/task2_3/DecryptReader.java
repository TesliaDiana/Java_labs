package task2_3;

import java.io.FilterReader;
import java.io.IOException;
import java.io.Reader;

public class DecryptReader extends FilterReader {
    private final int keyShift;

    public DecryptReader(Reader in, char keyChar) {
        super(in);
        this.keyShift = (int) keyChar;
    }

    @Override
    public int read() throws IOException {
        int c = super.read();
        if (c == -1) {
            return -1;
        }
        return c - keyShift;
    }

    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        int charsRead = super.read(cbuf, off, len);
        if (charsRead == -1) {
            return -1;
        }
        for (int i = off; i < off + charsRead; i++) {
            cbuf[i] = (char) (cbuf[i] - keyShift);
        }
        return charsRead;
    }
}
