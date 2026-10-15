/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + * While every precaution has been taken in the preparation of this resource,  assumes no
 * + responsibility for errors or omissions, or for damages resulting from the use of the information
 * + contained herein
 * + No part of this resource may be reproduced, stored in a retrieval system, or transmitted, in any
 * + form or by any means, electronic, mechanical, photocopying, recording, or otherwise, without the
 * + prior written permission.
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy.http.request;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class HttpRequestImpl implements HttpRequest {
    /* TODO#2 HttpRequest를 구현 합니다.
    *  test/java/com/nhnacademy/http/request/HttpRequestImplTest TestCode를 실행하고 검증 합니다.
    */
    private final Socket client;

    private String method;
    private String requestURI;
    private final Map<String, String> parameterMap = new HashMap<>();
    private final Map<String, String> headerMap = new HashMap<>();
    private final Map<String, Object> attributeMap = new HashMap<>();
    private boolean parsed = false;

    public HttpRequestImpl(Socket client) {
        if (Objects.isNull(client)) {
            throw new IllegalArgumentException("client is null");
        }
        this.client = client;
    }

    private void parse() {
        if (parsed) {
            return;
        }
        parsed = true;

        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));

            String requestLine = reader.readLine();
            if (Objects.isNull(requestLine) || requestLine.isEmpty()) {
                return;
            }
            String[] parts = requestLine.split(" ");
            method = parts[0];
            String target = parts.length > 1 ? parts[1] : "/";

            int questionIndex = target.indexOf('?');
            if (questionIndex >= 0) {
                requestURI = target.substring(0, questionIndex);
                parseQueryString(target.substring(questionIndex + 1));
            } else {
                requestURI = target;
            }

            while (true) {
                String line = reader.readLine();
                if (Objects.isNull(line) || line.isEmpty()) {
                    break;
                }
                int colonIndex = line.indexOf(':');
                if (colonIndex > 0) {
                    String name = line.substring(0, colonIndex).trim().toLowerCase();
                    String value = line.substring(colonIndex + 1).trim();
                    headerMap.put(name, value);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void parseQueryString(String queryString) {
        for (String pair : queryString.split("&")) {
            int equalIndex = pair.indexOf('=');
            if (equalIndex < 0) {
                continue;
            }
            String name = URLDecoder.decode(pair.substring(0, equalIndex), StandardCharsets.UTF_8);
            String value = URLDecoder.decode(pair.substring(equalIndex + 1), StandardCharsets.UTF_8);
            parameterMap.put(name, value);
        }
    }

    @Override
    public String getMethod() {
        parse();
        return method;
    }

    @Override
    public String getParameter(String name) {
        parse();
        return parameterMap.get(name);
    }

    @Override
    public Map<String, String> getParameterMap() {
        parse();
        return parameterMap;
    }

    @Override
    public String getHeader(String name) {
        parse();
        return headerMap.get(name.toLowerCase());
    }

    @Override
    public void setAttribute(String name, Object o) {
        attributeMap.put(name, o);
    }

    @Override
    public Object getAttribute(String name) {
        return attributeMap.get(name);
    }

    @Override
    public String getRequestURI() {
        parse();
        return requestURI;
    }
}