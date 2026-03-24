package com.example.echo.filter;

import javax.servlet.ServletOutputStream;
import javax.servlet.WriteListener;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

public class ContentCachingResponseWrapper extends HttpServletResponseWrapper {

    private ByteArrayOutputStream contentBuffer = new ByteArrayOutputStream();
    private PrintWriter writer = null;

    public ContentCachingResponseWrapper(HttpServletResponse response) {
        super(response);
    }

    @Override
    public ServletOutputStream getOutputStream() throws IOException {
        return new ServletOutputStream() {
            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setWriteListener(WriteListener writeListener) {
            }

            @Override
            public void write(int b) throws IOException {
                contentBuffer.write(b);
            }

            @Override
            public void write(byte[] b) throws IOException {
                contentBuffer.write(b);
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                contentBuffer.write(b, off, len);
            }
        };
    }

    @Override
    public PrintWriter getWriter() throws IOException {
        if (writer == null) {
            writer = new PrintWriter(new StringWriter() {
                @Override
                public void write(char[] buf, int off, int len) {
                    String str = new String(buf, off, len);
                    contentBuffer.write(str.getBytes(), 0, str.getBytes().length);
                }

                @Override
                public void write(String s) {
                    contentBuffer.write(s.getBytes(), 0, s.getBytes().length);
                }
            });
        }
        return writer;
    }

    public byte[] getContentAsByteArray() {
        return contentBuffer.toByteArray();
    }

    public void copyBodyToResponse() throws IOException {
        byte[] content = getContentAsByteArray();
        getResponse().getOutputStream().write(content);
    }
}
