package com.nimap.user.security.filters;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

public class CachedBodyHttpServletResponse extends HttpServletResponseWrapper {

    private final ByteArrayOutputStream cachedContent = new ByteArrayOutputStream();
    private final ServletOutputStream outputStream;

    public CachedBodyHttpServletResponse(HttpServletResponse response) {
        super(response);
        this.outputStream = new ServletOutputStream() {
            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setWriteListener(WriteListener listener) {}

            @Override
            public void write(int b) throws IOException {
                cachedContent.write(b);
                response.getOutputStream().write(b);
            }
        };
    }

    @Override
    public ServletOutputStream getOutputStream() {
        return outputStream;
    }

    public byte[] getContentAsByteArray() {
        return cachedContent.toByteArray();
    }
}
