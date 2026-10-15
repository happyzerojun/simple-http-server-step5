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

package com.nhnacademy.http.response;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.Charset;
import java.util.Objects;

public class HttpResponseImpl implements HttpResponse {
    //TODO#4 HttpResponse를 구현 합니다.
    private final Socket socket;
    private String characterEncoding = "utf-8";
    private PrintWriter writer;

    public HttpResponseImpl(Socket socket) {
        if (Objects.isNull(socket)) {
            throw new IllegalArgumentException("socket is null");
        }
        this.socket = socket;
    }

    @Override
    public PrintWriter getWriter() throws IOException {
        // DataOutputStream을 이용해서 구현하세요
        if (Objects.isNull(writer)) {
            DataOutputStream outputStream = new DataOutputStream(socket.getOutputStream());
            writer = new PrintWriter(outputStream, false, Charset.forName(characterEncoding));
        }
        return writer;
    }

    @Override
    public void setCharacterEncoding(String charset) {
        this.characterEncoding = charset;
    }

    @Override
    public String getCharacterEncoding() {
        return characterEncoding;
    }
}