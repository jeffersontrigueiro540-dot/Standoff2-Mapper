package com.jefferson.standoffmapper;

interface IMapperService {
    void start(int startX, int startY, int endX, int endY, int durationMs);
    void stop();
    String getStatus();
    void testSwipe(int startX, int startY, int endX, int endY, int durationMs);
    void destroy() = 16777114;
}