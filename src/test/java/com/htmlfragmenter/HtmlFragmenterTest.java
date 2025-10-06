package com.htmlfragmenter;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class HtmlFragmenterTest {

    @Test
    public void testSimpleText() throws FragmentationException {
        HtmlFragmenter fragmenter = new HtmlFragmenter(50);
        String html = "This is a simple text without tags";
        
        List<String> fragments = fragmenter.fragment(html);
        
        assertEquals(1, fragments.size());
        assertEquals(html, fragments.get(0));
    }

    @Test
    public void testSimpleFragmentation() throws FragmentationException {
        HtmlFragmenter fragmenter = new HtmlFragmenter(30);
        String html = "<p>First paragraph</p><p>Second paragraph</p>";
        
        List<String> fragments = fragmenter.fragment(html);
        
        assertTrue(fragments.size() > 1);
        for (String fragment : fragments) {
            assertTrue(fragment.length() <= 30);
        }
    }

    @Test
    public void testNestedTags() throws FragmentationException {
        HtmlFragmenter fragmenter = new HtmlFragmenter(100);
        String html = "<p><b>Bold text</b> and <i>italic text</i></p>";
        
        List<String> fragments = fragmenter.fragment(html);
        
        assertNotNull(fragments);
        for (String fragment : fragments) {
            assertTrue(fragment.length() <= 100);
        }
    }

    @Test
    public void testNonSplittableTag() throws FragmentationException {
        HtmlFragmenter fragmenter = new HtmlFragmenter(200);
        String html = "<p><a href=\"https://example.com\">This is a long link that should not be split</a></p>";
        
        List<String> fragments = fragmenter.fragment(html);
        
        // Тег <a> не должен быть разорван
        for (String fragment : fragments) {
            // Проверяем, что если есть <a, то есть и </a>
            if (fragment.contains("<a ")) {
                assertTrue(fragment.contains("</a>"));
            }
        }
    }

    @Test
    public void testSplittableBlockTags() throws FragmentationException {
        HtmlFragmenter fragmenter = new HtmlFragmenter(80);
        String html = "<div><span><p>Content inside nested tags</p></span></div>";
        
        List<String> fragments = fragmenter.fragment(html);
        
        assertNotNull(fragments);
        for (String fragment : fragments) {
            assertTrue(fragment.length() <= 80);
        }
    }

    @Test
    public void testExceptionWhenCannotFit() {
        HtmlFragmenter fragmenter = new HtmlFragmenter(20);
        String html = "<a href=\"https://very-long-url-that-cannot-fit.com\">Link</a>";
        
        assertThrows(FragmentationException.class, () -> {
            fragmenter.fragment(html);
        });
    }

    @Test
    public void testEmptyString() throws FragmentationException {
        HtmlFragmenter fragmenter = new HtmlFragmenter(100);
        String html = "";
        
        List<String> fragments = fragmenter.fragment(html);
        
        assertTrue(fragments.isEmpty() || (fragments.size() == 1 && fragments.get(0).isEmpty()));
    }

    @Test
    public void testMultipleParagraphs() throws FragmentationException {
        HtmlFragmenter fragmenter = new HtmlFragmenter(50);
        String html = "<p>Paragraph 1</p><p>Paragraph 2</p><p>Paragraph 3</p>";
        
        List<String> fragments = fragmenter.fragment(html);
        
        assertTrue(fragments.size() >= 1);
        for (String fragment : fragments) {
            assertTrue(fragment.length() <= 50);
        }
    }

    @Test
    public void testPreservesTagStructure() throws FragmentationException {
        HtmlFragmenter fragmenter = new HtmlFragmenter(100);
        String html = "<div><p><b>Text</b></p></div>";
        
        List<String> fragments = fragmenter.fragment(html);

        for (String fragment : fragments) {
            int divOpen = countOccurrences(fragment, "<div");
            int divClose = countOccurrences(fragment, "</div>");
            assertEquals(divOpen, divClose);
        }
    }

    @Test
    public void testRealWorldExample() throws FragmentationException {
        HtmlFragmenter fragmenter = new HtmlFragmenter(200);
        String html = "<strong>Task list</strong>\n" +
                      "<p>User: John</p>\n" +
                      "<div><a href=\"https://example.com/task-1\"><code>TASK-1</code></a> Description 1</div>\n" +
                      "<div><a href=\"https://example.com/task-2\"><code>TASK-2</code></a> Description 2</div>";
        
        List<String> fragments = fragmenter.fragment(html);
        
        assertNotNull(fragments);
        for (String fragment : fragments) {
            assertTrue(fragment.length() <= 200);
        }
    }

    private int countOccurrences(String str, String substr) {
        int count = 0;
        int index = 0;
        while ((index = str.indexOf(substr, index)) != -1) {
            count++;
            index += substr.length();
        }
        return count;
    }
}

