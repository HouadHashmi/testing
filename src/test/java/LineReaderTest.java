import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LineReaderTest {
    private DynamicInputStream dynamicInputStream;

    @BeforeEach
    public void setUp() {
        dynamicInputStream = new DynamicInputStream();
    }

    @Test
    public void testReadLinesWithinTimeout() throws Exception {
        dynamicInputStream.addData("line1\nline2\nline3\nline4\nline5\n");
        LineReader lineReader = new LineReader(dynamicInputStream, 2000);

        List<String> lines = lineReader.readLines(3);

        assertEquals(3, lines.size());
        assertEquals("line1", lines.get(0));
        assertEquals("line2", lines.get(1));
        assertEquals("line3", lines.get(2));
    }

    @Test
    public void testReadLinesWithDelayedData() throws Exception {
        LineReader lineReader = new LineReader(dynamicInputStream, 2000);

        Thread dataProducer = new Thread(() -> {
            try {
                Thread.sleep(500);
                dynamicInputStream.addData("line1\nline2\n");
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        dataProducer.start();
        List<String> lines = lineReader.readLines(3);

        assertEquals(2, lines.size());
        assertEquals("line1", lines.get(0));
        assertEquals("line2", lines.get(1));

        dataProducer.join();
    }

    @Test
    public void testReadLinesStreamClosed() throws Exception {
        dynamicInputStream.addData("line1\nline2\n");
        dynamicInputStream.closeStream();
        LineReader lineReader = new LineReader(dynamicInputStream, 2000);

        List<String> lines = lineReader.readLines(3);

        assertEquals(2, lines.size());
        assertEquals("line1", lines.get(0));
        assertEquals("line2", lines.get(1));
    }

    @Test
    public void testReadLinesNoDataWithinTimeout() throws Exception {
        LineReader lineReader = new LineReader(dynamicInputStream, 1000);

        List<String> lines = lineReader.readLines(3);

        assertTrue(lines.isEmpty());
    }

    @Test
    public void testReadLinesHandlesStreamEndGracefully() throws Exception {
        dynamicInputStream.addData("line1\nline2\nline3\nline4\nline5\n");
        LineReader lineReader = new LineReader(dynamicInputStream, 2000);

        // Read more lines than available in the stream
        List<String> lines = lineReader.readLines(10);

        assertEquals(5, lines.size());
        assertEquals("line1", lines.get(0));
        assertEquals("line2", lines.get(1));
        assertEquals("line3", lines.get(2));
        assertEquals("line4", lines.get(3));
        assertEquals("line5", lines.get(4));
    }

    @Test
    public void testReadLinesMultipleInvocations() throws Exception {
        dynamicInputStream.addData("line1\nline2\nline3\nline4\nline5\n");
        LineReader lineReader = new LineReader(dynamicInputStream, 2000);

        List<String> firstBatch = lineReader.readLines(2);
        assertEquals(2, firstBatch.size());
        assertEquals("line1", firstBatch.get(0));
        assertEquals("line2", firstBatch.get(1));

        List<String> secondBatch = lineReader.readLines(2);
        assertEquals(2, secondBatch.size());
        assertEquals("line3", secondBatch.get(0));
        assertEquals("line4", secondBatch.get(1));

        List<String> thirdBatch = lineReader.readLines(2);
        assertEquals(1, thirdBatch.size());
        assertEquals("line5", thirdBatch.get(0));
    }
}