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

package com.nhnacademy.http.channel;

import com.nhnacademy.http.request.HttpRequest;
import com.nhnacademy.http.request.HttpRequestImpl;
import com.nhnacademy.http.response.HttpResponse;
import com.nhnacademy.http.response.HttpResponseImpl;
import com.nhnacademy.http.util.ResponseUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.Socket;
import java.nio.charset.Charset;
import java.util.Objects;

@Slf4j
public class HttpJob implements Executable {

    private final HttpRequest httpRequest;
    private final HttpResponse httpResponse;

    private final Socket client;

    public HttpJob(Socket client) {
        /*TODO#5 client null check, IllegalArgumentException 발생 합니다. 적절한 ErrorMessage를 작성하세요
            httpRequest, httpResponse, client 초기화 합니다.
         */
        // client가 null이면 요청/응답 객체를 만들 수 없으므로 예외 발생
        if (Objects.isNull(client)) {
            throw new IllegalArgumentException("client socket is null");
        }
        this.httpRequest = new HttpRequestImpl(client);
        this.httpResponse = new HttpResponseImpl(client);
        this.client = client;
    }

    public HttpRequest getHttpRequest() {
        return httpRequest;
    }

    @Override
    public void execute(){

        log.debug("method:{}", httpRequest.getMethod());
        log.debug("uri:{}", httpRequest.getRequestURI());
        log.debug("clinet-closed:{}",client.isClosed());

        String responseBody = null;
        String responseHeader = null;

        /*TODO#6 /index.html을 요청시  httpRequest.getRequestURI()에 해당되는 html 파일이 존재 하지 않는다면  Http Status Code : 404 Not Found 응답 합니다.
             - ex) /index.html 요청이 온다면 ->  /resources/index.html이 존재하지 않는다면 404 응답 합니다.
             - ResponseUtils.isExist(httpRequest.getRequestURI()) 이용하여 구현합니다.
             - ResponseUtils.tryGetBodyFromFile() - responseBody에 응답할 html 파일을 읽습니다
             - ResponseUtils.createResponseHeader() - responseHeader 를 생성 합니다.
        */
        if(!ResponseUtils.isExist(httpRequest.getRequestURI())){
            //404 - not -found
            // 요청한 파일이 없으면 /404.html을 읽어서 404 상태코드로 응답
            try {
                responseBody = ResponseUtils.tryGetBodyFromFile(ResponseUtils.DEFAULT_404);
            } catch (IOException e) {
                log.error("404.html read error : {}", e.getMessage(), e);
                responseBody = "";
            }
            // Content-Length는 문자 수가 아니라 byte 수여야 합니다.
            responseHeader = ResponseUtils.createResponseHeader(404, httpResponse.getCharacterEncoding(),
                    responseBody.getBytes(Charset.forName(httpResponse.getCharacterEncoding())).length);
        }else{
            //파일이 존재 한다면..
            /*TODO#8 responseBody에 응답할 html 파일을 읽습니다.
              - ResponseUtils.tryGetBodyFromFile(httpRequest.getRequestURI()) 이용하여 구현 합니다.
            */
            // 요청 URI에 해당하는 html 파일을 읽고 200 OK 헤더 생성
            try {
                responseBody = ResponseUtils.tryGetBodyFromFile(httpRequest.getRequestURI());
            } catch (IOException e) {
                log.error("file read error : {}", e.getMessage(), e);
                responseBody = "";
            }
            responseHeader = ResponseUtils.createResponseHeader(200, httpResponse.getCharacterEncoding(),
                    responseBody.getBytes(Charset.forName(httpResponse.getCharacterEncoding())).length);
        }

        //TODO#12 BufferWriter를 사용 하여 responseHeader, responseBody를 client에게 응답 합니다.
        // httpResponse.getWriter()(PrintWriter)를 BufferedWriter로 감싸서 header + body를 한 번에 전송
        try {
            BufferedWriter bufferedWriter = new BufferedWriter(httpResponse.getWriter());
            bufferedWriter.write(responseHeader);
            bufferedWriter.write(responseBody);
            bufferedWriter.flush();
        } catch (IOException e) {
            log.error("response write error : {}", e.getMessage(), e);
        } finally {
            //TODO#13 client에게 응답 후 cleint와 연결을 종료 합니다.
            // 응답이 끝나면 (예외가 나더라도) socket을 닫아 연결을 종료
            try {
                client.close();
            } catch (IOException e) {
                log.error("client close error : {}", e.getMessage(), e);
            }
        }

    }
}