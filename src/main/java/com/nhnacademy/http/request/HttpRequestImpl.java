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
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class HttpRequestImpl implements HttpRequest {
    /* TODO#2 HttpRequest를 구현 합니다.
    *  test/java/com/nhnacademy/http/request/HttpRequestImplTest TestCode를 실행하고 검증 합니다.
    */

    private final Socket client;

    // 요청 라인/헤더를 파싱해서 저장해 두는 필드들
    private String method;
    private String requestURI;
    private final Map<String, String> parameterMap = new HashMap<>();
    private final Map<String, String> headerMap = new HashMap<>();
    // view(html)에 값을 전달하기 위한 attribute 저장소
    private final Map<String, Object> attributeMap = new HashMap<>();

    public HttpRequestImpl(Socket client) {
        // client null check
        if (Objects.isNull(client)) {
            throw new IllegalArgumentException("client socket is null");
        }
        this.client = client;
        // 생성 시점에 InputStream을 읽어서 request를 파싱 합니다.
        initialize();
    }

    private void initialize() {
        // reader를 close하면 socket도 닫히므로 try-with-resources를 사용하지 않습니다.
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream(), "UTF-8"));

            // 1. 첫 줄(Request Line) 파싱 : GET /index.html?id=marco HTTP/1.1
            String requestLine = reader.readLine();
            if (Objects.isNull(requestLine) || requestLine.isBlank()) {
                return;
            }
            parseRequestLine(requestLine);

            // 2. 헤더 파싱 : 빈 줄(헤더 끝) 또는 스트림 끝(null)까지 "key: value" 형태로 읽습니다.
            while (true) {
                String line = reader.readLine();
                if (Objects.isNull(line) || line.isEmpty()) {
                    break;
                }
                parseHeader(line);
            }
        } catch (IOException e) {
            log.error("request parse error : {}", e.getMessage(), e);
        }
    }

    private void parseRequestLine(String requestLine) {
        // 공백 기준으로 [method, uri(+queryString), version] 분리
        String[] tokens = requestLine.split(" ");
        this.method = tokens[0];

        String uri = tokens.length > 1 ? tokens[1] : "/";
        // '?' 기준으로 경로와 queryString 분리
        int queryIndex = uri.indexOf('?');
        if (queryIndex >= 0) {
            this.requestURI = uri.substring(0, queryIndex);
            parseQueryString(uri.substring(queryIndex + 1));
        } else {
            this.requestURI = uri;
        }
    }

    private void parseQueryString(String queryString) {
        // id=marco&age=40 -> '&'로 나누고 '='로 key/value 분리
        for (String pair : queryString.split("&")) {
            if (pair.isEmpty()) {
                continue;
            }
            String[] keyValue = pair.split("=", 2);
            String value = keyValue.length > 1 ? keyValue[1] : "";
            parameterMap.put(keyValue[0], value);
        }
    }

    private void parseHeader(String line) {
        // 첫 번째 ':' 기준으로 분리 (Host: localhost:8080 처럼 값에 ':'가 있을 수 있음)
        int index = line.indexOf(':');
        if (index < 0) {
            return;
        }
        String key = line.substring(0, index).trim();
        String value = line.substring(index + 1).trim();
        headerMap.put(key, value);
    }

    @Override
    public String getMethod() {
        return method;
    }

    @Override
    public String getParameter(String name) {
        return parameterMap.get(name);
    }

    @Override
    public Map<String, String> getParameterMap() {
        return parameterMap;
    }

    @Override
    public String getHeader(String name) {
        return headerMap.get(name);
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
        return requestURI;
    }
}
