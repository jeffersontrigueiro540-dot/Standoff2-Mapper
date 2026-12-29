package com.jefferson.standoffmapper;

interface IMapperService {
    void start(int startX, int startY, int endX, int endY, int durationMs) = 1;
    void stop() = 2;
    String getStatus() = 3;
    void testSwipe(int startX, int startY, int endX, int endY, int durationMs) = 4;
    void destroy() = 16777114;
}