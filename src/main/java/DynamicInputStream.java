import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class DynamicInputStream extends InputStream {
    private final BlockingQueue<Byte> queue = new LinkedBlockingQueue<>();
    private volatile boolean closed = false;

    public void addData(String data) throws IOException {
        if (closed) {
            throw new IOException("Stream is closed");
        }
        for (char c : data.toCharArray()) {
            queue.offer((byte) c);
        }
    }

    public void closeStream() {
        closed = true;
    }

    @Override
    public int read() throws IOException {
        if (closed && queue.isEmpty()) {
            return -1;
        }
        try {
            return queue.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    @Override
    public int available() throws IOException {
        return queue.size();
    }
}