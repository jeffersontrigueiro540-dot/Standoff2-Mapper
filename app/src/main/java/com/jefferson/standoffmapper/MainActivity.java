package com.jefferson.standoffmapper;

import android.app.Activity;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.graphics.Color;
import android.graphics.Point;
import android.os.Bundle;
import android.os.IBinder;
import android.provider.Settings;
import android.view.WindowManager;
import android.widget.*;
import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private static final int REQUEST_SHIZUKU = 41;
    private EditText sx, sy, ex, ey, duration;
    private TextView status;
    private IMapperService mapper;
    private boolean binding;
    private final Shizuku.OnRequestPermissionResultListener permissionListener =
        (requestCode, grantResult) -> runOnUiThread(() -> {
            if (requestCode == REQUEST_SHIZUKU && grantResult == android.content.pm.PackageManager.PERMISSION_GRANTED) bindMapper();
            else setStatus("Permissão Shizuku não concedida.");
        });
    private final ServiceConnection connection = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder service) {
            mapper = IMapperService.Stub.asInterface(service);
            binding = false;
            setStatus("Backend Shizuku conectado. Pronto para configurar.");
        }
        @Override public void onServiceDisconnected(ComponentName name) {
            mapper = null;
            binding = false;
            setStatus("Serviço desconectado. Abra o Shizuku e reconecte.");
        }
    };

    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }
    private TextView label(String s) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(14);
        t.setTextColor(Color.rgb(35,42,55)); t.setPadding(0,dp(7),0,dp(7)); return t;
    }
    private EditText field(String value, String hint) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setText(value);
        e.setHint(hint); e.setInputType(8194); return e;
    }
    private Button button(String text, LinearLayout root) {
        Button b = new Button(this); b.setText(text); root.addView(b); return b;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Shizuku.addRequestPermissionResultListener(permissionListener);
        android.content.SharedPreferences p = getSharedPreferences("mapper", MODE_PRIVATE);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this); root.setOrientation(1);
        root.setPadding(dp(20),dp(22),dp(20),dp(28)); root.setBackgroundColor(Color.rgb(246,248,252));
        scroll.addView(root);

        TextView title = label("STANDOFF MAPPER • INPUT ENGINE 2.0");
        title.setTextSize(21); title.setTypeface(null,1); root.addView(title);
        root.addView(label("Mapeador Android com backend Shizuku. O leitor observa eventos físicos e envia gestos touchscreen pelo serviço do sistema. Não precisa root; precisa Shizuku iniciado e autorizado."));

        root.addView(label("1. BACKEND"));
        Button openShizuku = button("ABRIR / CONFIGURAR SHIZUKU", root);
        openShizuku.setOnClickListener(v -> {
            try { startActivity(getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api")); }
            catch (Exception e) { Toast.makeText(this,"Instale o Shizuku primeiro.",Toast.LENGTH_LONG).show(); }
        });
        Button connect = button("CONECTAR E AUTORIZAR", root);
        connect.setOnClickListener(v -> connectShizuku());

        root.addView(label("2. EDITOR DE GESTO • TECLA 2 → ARRASTO"));
        root.addView(label("Defina início e fim em porcentagem da tela. Use o botão de teste antes de entrar no jogo."));
        sx=field(p.getString("sx","88"),"Início X %"); sy=field(p.getString("sy","82"),"Início Y %"); ex=field(p.getString("ex","88"),"Fim X %"); ey=field(p.getString("ey","70"),"Fim Y %");
        duration=field(p.getString("duration","180"),"Duração ms");
        pair(root,"Início X (%)",sx,"Início Y (%)",sy);
        pair(root,"Fim X (%)",ex,"Fim Y (%)",ey);
        root.addView(label("Duração do arrasto (ms)")); root.addView(duration);

        Button save=button("SALVAR PERFIL",root);
        save.setOnClickListener(v -> saveSettings());
        Button test=button("TESTAR GESTO AGORA",root);
        test.setOnClickListener(v -> { if (!ensureMapper()) return; try { int[] c=coordinates(); mapper.testSwipe(c[0],c[1],c[2],c[3],c[4]); setStatus("Teste enviado. Confira o toque na tela."); } catch(Exception e){setStatus("Erro nos valores: use números de 0 a 100.");} });
        Button start=button("INICIAR MAPEAMENTO (TECLA 2)",root);
        start.setOnClickListener(v -> { if (!ensureMapper()) return; try { saveSettings(); int[] c=coordinates(); mapper.start(c[0],c[1],c[2],c[3],c[4]); setStatus("Mapeamento solicitado. Pressione 2 no teclado físico."); } catch(Exception e){setStatus("Não foi possível iniciar: revise as coordenadas.");} });
        Button stop=button("PARAR MAPEAMENTO",root);
        stop.setOnClickListener(v -> { try { if(mapper!=null) mapper.stop(); setStatus("Mapeamento parado."); } catch(Exception e){setStatus("Falha ao parar serviço.");} });

        root.addView(label("3. DIAGNÓSTICO"));
        status=label("Status: desconectado. Inicie o Shizuku, autorize e conecte."); status.setTextSize(14); status.setTextColor(Color.rgb(20,90,65)); root.addView(status);
        Button refresh=button("ATUALIZAR STATUS",root);
        refresh.setOnClickListener(v -> { try { if(mapper!=null) setStatus(mapper.getStatus()); else setStatus("Backend ainda não conectado."); } catch(Exception e){setStatus("Serviço indisponível.");} });

        root.addView(label("Aviso: o funcionamento depende de o Android permitir leitura do dispositivo de entrada e injeção de toque no firmware. Alguns jogos podem restringir entradas remapeadas; não há garantia contra bloqueios do jogo. Teste primeiro no treino."));
        setContentView(scroll);
    }

    private void connectShizuku() {
        if (!Shizuku.pingBinder()) { setStatus("Shizuku não está ativo. Abra o Shizuku, faça o pareamento pela Depuração sem fio e toque em Iniciar."); return; }
        try {
            if (Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED) bindMapper();
            else Shizuku.requestPermission(REQUEST_SHIZUKU);
        } catch (Exception e) { setStatus("Não foi possível pedir autorização: " + e.getClass().getSimpleName()); }
    }

    private void bindMapper() {
        if (binding || mapper != null) return;
        try {
            Shizuku.UserServiceArgs args = new Shizuku.UserServiceArgs(new ComponentName(this, MapperUserService.class))
                .tag("standoff-mapper-engine").version(2).processNameSuffix("mapper").daemon(false);
            binding=true;
            Shizuku.bindUserService(args, connection);
            setStatus("Solicitando conexão com o serviço privilegiado...");
        } catch (Exception e) { binding=false; setStatus("Falha ao conectar: " + e.getClass().getSimpleName()); }
    }

    private boolean ensureMapper() {
        if (mapper != null) return true;
        connectShizuku();
        Toast.makeText(this,"Conecte o Shizuku e tente novamente.",Toast.LENGTH_LONG).show();
        return false;
    }

    private int[] coordinates() {
        float a=Float.parseFloat(sx.getText().toString()), b=Float.parseFloat(sy.getText().toString());
        float c=Float.parseFloat(ex.getText().toString()), d=Float.parseFloat(ey.getText().toString());
        int ms=Integer.parseInt(duration.getText().toString());
        if(a<0||a>100||b<0||b>100||c<0||c>100||d<0||d>100||ms<40||ms>1200) throw new IllegalArgumentException();
        Point size=new Point(); WindowManager wm=(WindowManager)getSystemService(WINDOW_SERVICE); wm.getDefaultDisplay().getRealSize(size);
        return new int[]{Math.round(a*size.x/100f),Math.round(b*size.y/100f),Math.round(c*size.x/100f),Math.round(d*size.y/100f),ms};
    }

    private void saveSettings() {
        try {
            coordinates();
            getSharedPreferences("mapper",MODE_PRIVATE).edit()
                .putString("sx",sx.getText().toString()).putString("sy",sy.getText().toString())
                .putString("ex",ex.getText().toString()).putString("ey",ey.getText().toString())
                .putString("duration",duration.getText().toString()).apply();
            Toast.makeText(this,"Perfil salvo.",Toast.LENGTH_SHORT).show();
        } catch(Exception e) { Toast.makeText(this,"Coordenadas 0–100 e duração 40–1200 ms.",Toast.LENGTH_LONG).show(); }
    }

    private void pair(LinearLayout root,String a,EditText x,String b,EditText y) {
        LinearLayout row=new LinearLayout(this); row.setOrientation(0);
        LinearLayout left=new LinearLayout(this); left.setOrientation(1); left.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout right=new LinearLayout(this); right.setOrientation(1); right.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        left.addView(label(a)); left.addView(x); right.addView(label(b)); right.addView(y); row.addView(left); row.addView(right); root.addView(row);
    }
    private void setStatus(String s) { if(status!=null) status.setText("Status: "+s); }
    @Override protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        super.onDestroy();
    }
}