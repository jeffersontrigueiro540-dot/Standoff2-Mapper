package com.jefferson.standoffmapper;

import android.os.RemoteException;
import android.os.SystemClock;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

/**
 * Runs inside Shizuku's shell-identity UserService. Reads hardware key events
 * from getevent and injects a single touchscreen swipe for each physical KEY_2.
 */
public final class MapperUserService extends IMapperService.Stub {
    private final AtomicBoolean running = new AtomicBoolean(false);
    private volatile Process reader;
    private volatile Thread worker;
    private volatile String status = "Serviço pronto; aguardando ativação.";
    private volatile int sx, sy, ex, ey, duration = 180;
    private volatile long lastTrigger;

    @Override public synchronized void start(int startX, int startY, int endX, int endY, int durationMs) {
        sx = Math.max(0, startX); sy = Math.max(0, startY);
        ex = Math.max(0, endX); ey = Math.max(0, endY);
        duration = Math.max(40, Math.min(1200, durationMs));
        if (running.get()) return;
        running.set(true);
        worker = new Thread(this::readInput, "mapper-getevent");
        worker.setDaemon(true);
        worker.start();
        status = "Leitor iniciado; verificando eventos físicos.";
    }

    @Override public synchronized void stop() {
        running.set(false);
        Process p = reader;
        if (p != null) p.destroy();
        reader = null;
        status = "Mapeamento parado.";
    }

    @Override public String getStatus() { return status; }

    @Override public void testSwipe(int x1, int y1, int x2, int y2, int ms) {
        injectSwipe(x1, y1, x2, y2, ms);
    }

    private void readInput() {
        try {
            // getevent -lt prints symbolic Linux input events on supported Android builds.
            reader = new ProcessBuilder("/system/bin/getevent", "-lt").redirectErrorStream(true).start();
            status = "Lendo teclado/controlador. Pressione 2 para testar.";
            BufferedReader br = new BufferedReader(new InputStreamReader(reader.getInputStream()));
            String line;
            while (running.get() && (line = br.readLine()) != null) {
                String upper = line.toUpperCase();
                if ((upper.contains("KEY_2") || upper.contains("KEY_KP2"))
                        && (upper.endsWith("DOWN") || upper.contains(" DOWN"))) {
                    long now = SystemClock.elapsedRealtime();
                    if (now - lastTrigger > 280) {
                        lastTrigger = now;
                        injectSwipe(sx, sy, ex, ey, duration);
                        status = "Tecla 2 detectada — gesto enviado.";
                    }
                }
            }
            if (running.get()) status = "Leitor encerrou. Verifique acesso aos dispositivos de entrada.";
        } catch (Exception e) {
            status = "Falha ao ler teclado: " + e.getClass().getSimpleName() + ". Verifique Shizuku e permissões.";
        } finally {
            running.set(false);
            Process p = reader;
            if (p != null) p.destroy();
            reader = null;
        }
    }

    private void injectSwipe(int x1, int y1, int x2, int y2, int ms) {
        try {
            Process p = new ProcessBuilder("/system/bin/input", "swipe",
                    String.valueOf(x1), String.valueOf(y1), String.valueOf(x2), String.valueOf(y2),
                    String.valueOf(Math.max(40, Math.min(1200, ms)))).redirectErrorStream(true).start();
            int code = p.waitFor();
            status = code == 0 ? "Gesto enviado pelo serviço do sistema." : "Falha ao injetar toque (código " + code + ").";
        } catch (Exception e) {
            status = "Erro ao enviar gesto: " + e.getClass().getSimpleName();
        }
    }

    @Override public void destroy() throws RemoteException {
        stop();
        System.exit(0);
    }
}