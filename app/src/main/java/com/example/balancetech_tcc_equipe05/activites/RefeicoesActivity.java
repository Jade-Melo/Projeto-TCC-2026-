package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.balancetech_tcc_equipe05.R;
import com.example.balancetech_tcc_equipe05.activites.classes.AppDatabase;
import com.example.balancetech_tcc_equipe05.activites.classes.RegistroAlimentar;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RefeicoesActivity extends AppCompatActivity {

    private static final int VERDE = Color.rgb(87, 144, 92);
    private static final int VERDE_ESCURO = Color.rgb(53, 107, 67);
    private int PRETO;
    private int CINZA;
    private int BRANCO;

    private Bundle refeicoes = new Bundle();
    private IntegracaoAlimentacao.Metas metas;
    private int numeroConsulta;
    private ImageButton btnPerfilRefeicoes;

    private Map<String, ArrayList<RegistroAlimentar>> registrosPorRefeicao =
            new HashMap<>();

    private static class ItemPorcao {
        RegistroAlimentar registro;
        int indice;
        Bundle porcao;

        ItemPorcao(RegistroAlimentar registro, int indice, Bundle porcao) {
            this.registro = registro;
            this.indice = indice;
            this.porcao = porcao;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        BRANCO = getColor(R.color.bt_surface);
        PRETO = getColor(R.color.bt_text);
        CINZA = getColor(R.color.bt_secondary);

        setContentView(R.layout.activity_refeicoes);
        NavegacaoInferior.aplicar(this);

        findViewById(R.id.btnMenu).setOnClickListener(v ->
                MenuActivity.abrir(this)
        );

        btnPerfilRefeicoes = findViewById(R.id.btnPerfilRefeicoes);
        btnPerfilRefeicoes.setOnClickListener(v ->
                startActivity(new Intent(this, PerfilActivity.class))
        );

        FotoPerfil.aplicarFormatoRedondo(btnPerfilRefeicoes);
        atualizarFotoPerfil();

        for (Alimentacao.Refeicao refeicao : Alimentacao.Refeicao.values()) {
            View botao = findViewById(refeicao.botao);

            botao.setOnClickListener(v -> {
                Intent intent = new Intent(this, MontePratoActivity.class);
                intent.putExtra(Alimentacao.EXTRA_REFEICAO, refeicao.name());
                startActivityForResult(intent, 1);
            });

            View linha = (View) botao.getParent();
            linha.setOnClickListener(v -> mostrarRefeicao(refeicao));
        }

        atualizarTotais();
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarFotoPerfil();

        metas = null;
        carregarRefeicoes();

        final int usuario = SessaoUsuario.atual();

        MetasPerfil.carregar(this, carregadas -> {
            if (!isFinishing()
                    && !isDestroyed()
                    && usuario == SessaoUsuario.atual()) {

                metas = carregadas;
                atualizarTotais();
            }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        carregarRefeicoes();
    }

    private void carregarRefeicoes() {
        final int usuario = SessaoUsuario.atual();
        final int consultaAtual = ++numeroConsulta;

        refeicoes = new Bundle();
        registrosPorRefeicao = new HashMap<>();

        atualizarTotais();

        if (usuario <= 0) {
            avisar("Entre na sua conta para consultar as refeições.");
            return;
        }

        Calendar calendario = Calendar.getInstance();

        calendario.set(Calendar.HOUR_OF_DAY, 0);
        calendario.set(Calendar.MINUTE, 0);
        calendario.set(Calendar.SECOND, 0);
        calendario.set(Calendar.MILLISECOND, 0);

        final long inicio = calendario.getTimeInMillis();

        calendario.add(Calendar.DAY_OF_MONTH, 1);

        final long fim = calendario.getTimeInMillis();

        new Thread(() -> {
            try {
                List<RegistroAlimentar> registros =
                        AppDatabase.getDatabase(getApplicationContext())
                                .registroAlimentarDao()
                                .consultarPeriodo(usuario, inicio, fim);

                Bundle resultado = new Bundle();

                Map<String, ArrayList<RegistroAlimentar>> registrosCarregados =
                        new HashMap<>();

                for (RegistroAlimentar registro : registros) {

                    ArrayList<Bundle> itens =
                            resultado.getParcelableArrayList(registro.refeicao);

                    if (itens == null) {
                        itens = new ArrayList<>();
                    }

                    itens.addAll(BalanceApplication.lerPorcoes(registro));

                    resultado.putParcelableArrayList(registro.refeicao, itens);

                    ArrayList<RegistroAlimentar> listaRegistros =
                            registrosCarregados.get(registro.refeicao);

                    if (listaRegistros == null) {
                        listaRegistros = new ArrayList<>();
                    }

                    listaRegistros.add(registro);

                    registrosCarregados.put(registro.refeicao, listaRegistros);
                }

                runOnUiThread(() -> {
                    if (!consultaValida(consultaAtual, usuario)) return;

                    refeicoes = resultado;
                    registrosPorRefeicao = registrosCarregados;

                    atualizarTotais();
                });

            } catch (Exception erro) {
                android.util.Log.e(
                        "BalanceTech",
                        "Erro ao consultar refeições",
                        erro
                );

                runOnUiThread(() -> {
                    if (consultaValida(consultaAtual, usuario)) {
                        avisar("Não foi possível carregar as refeições.");
                    }
                });
            }
        }, "balance-refeicoes").start();
    }

    private boolean consultaValida(int consulta, int usuario) {
        return !isFinishing()
                && !isDestroyed()
                && consulta == numeroConsulta
                && usuario == SessaoUsuario.atual();
    }

    private ArrayList<Bundle> porcoesDaRefeicao(String refeicao) {
        ArrayList<Bundle> itens =
                refeicoes.getParcelableArrayList(refeicao);

        return itens == null ? new ArrayList<>() : itens;
    }

    private void atualizarTotais() {
        Alimentacao.Totais total = new Alimentacao.Totais();

        for (Alimentacao.Refeicao refeicao : Alimentacao.Refeicao.values()) {

            ArrayList<Bundle> itens = porcoesDaRefeicao(refeicao.name());

            Alimentacao.Totais subtotal = new Alimentacao.Totais();
            subtotal.somar(itens);

            mostrarValor(refeicao.textoCalorias, subtotal.kcal, 0, " kcal");

            total.somar(itens);
        }

        mostrarValor(
                R.id.txtCaloriasTotal,
                total.kcal,
                metas == null ? 0 : metas.kcal,
                " kcal"
        );

        mostrarValor(
                R.id.txtCarboidratosTotal,
                total.carboidratos,
                metas == null ? 0 : metas.carboidratos,
                " g"
        );

        mostrarValor(
                R.id.txtProteinasTotal,
                total.proteina,
                metas == null ? 0 : metas.proteina,
                " g"
        );

        mostrarValor(
                R.id.txtGordurasTotal,
                total.gordura,
                metas == null ? 0 : metas.gordura,
                " g"
        );
    }

    private void mostrarValor(
            int id,
            double valor,
            double meta,
            String unidade
    ) {
        TextView texto = findViewById(id);
        texto.setText(Alimentacao.comMeta(valor, meta, unidade));
    }

    // ---------------------------------------------------------
    // LISTA PERSONALIZADA DE ALIMENTOS
    // ---------------------------------------------------------

    private void mostrarRefeicao(Alimentacao.Refeicao refeicao) {

        ArrayList<RegistroAlimentar> registros =
                registrosPorRefeicao.get(refeicao.name());

        List<ItemPorcao> itens = new ArrayList<>();

        if (registros != null) {
            for (RegistroAlimentar registro : registros) {

                List<Bundle> porcoes = BalanceApplication.lerPorcoes(registro);

                for (int i = 0; i < porcoes.size(); i++) {
                    itens.add(new ItemPorcao(registro, i, porcoes.get(i)));
                }
            }
        }

        if (itens.isEmpty()) {
            mostrarDialogoVazio(refeicao.rotulo);
            return;
        }

        LinearLayout conteudo = criarConteudoDialogo();

        adicionarTitulo(conteudo, refeicao.rotulo);

        adicionarTexto(
                conteudo,
                "Alimentos registrados",
                CINZA,
                14,
                false
        );

        ScrollView scroll = new ScrollView(this);

        LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(LinearLayout.VERTICAL);

        for (ItemPorcao item : itens) {

            TextView alimento = criarTexto(
                    Alimentacao.descricao(item.porcao),
                    PRETO,
                    15,
                    true
            );

            alimento.setPadding(dp(14), dp(14), dp(14), dp(14));
            alimento.setBackground(criarFundo(BRANCO, VERDE, 12, 1));
            alimento.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout.LayoutParams parametros =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            parametros.setMargins(0, dp(5), 0, dp(5));

            lista.addView(alimento, parametros);

            alimento.setOnClickListener(v ->
                    mostrarConfirmacaoRemocao(item)
            );
        }

        scroll.addView(lista);

        LinearLayout.LayoutParams parametrosScroll =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(260)
                );

        parametrosScroll.setMargins(0, dp(12), 0, dp(8));

        conteudo.addView(scroll, parametrosScroll);

        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setView(conteudo)
                .create();

        TextView fechar = criarBotao("FECHAR", true);

        LinearLayout.LayoutParams parametrosFechar =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(46)
                );

        parametrosFechar.setMargins(0, dp(15), 0, 0);

        conteudo.addView(fechar, parametrosFechar);

        fechar.setOnClickListener(v -> dialogo.dismiss());

        dialogo.show();
        personalizarJanela(dialogo);
    }

    // ---------------------------------------------------------
    // CONFIRMAÇÃO DE REMOÇÃO
    // ---------------------------------------------------------

    private void mostrarConfirmacaoRemocao(ItemPorcao item) {

        String nome = item.porcao.getString("nome", "este alimento");

        LinearLayout conteudo = criarConteudoDialogo();

        adicionarTitulo(conteudo, "Remover alimento?");

        adicionarTexto(
                conteudo,
                "Deseja remover " + nome + " desta refeição?",
                PRETO,
                16,
                false
        );

        adicionarTexto(
                conteudo,
                "Os outros alimentos serão mantidos.",
                CINZA,
                14,
                false
        );

        LinearLayout botoes = new LinearLayout(this);
        botoes.setOrientation(LinearLayout.HORIZONTAL);
        botoes.setGravity(Gravity.CENTER);
        botoes.setPadding(0, dp(20), 0, 0);

        TextView cancelar = criarBotao("CANCELAR", false);
        TextView remover = criarBotao("REMOVER", true);

        LinearLayout.LayoutParams parametrosBotao =
                new LinearLayout.LayoutParams(
                        0,
                        dp(46),
                        1
                );

        parametrosBotao.setMargins(dp(4), 0, dp(4), 0);

        botoes.addView(cancelar, parametrosBotao);
        botoes.addView(remover, parametrosBotao);

        conteudo.addView(botoes);

        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setView(conteudo)
                .create();

        cancelar.setOnClickListener(v -> dialogo.dismiss());

        remover.setOnClickListener(v -> {
            dialogo.dismiss();
            removerPorcao(item);
        });

        dialogo.show();
        personalizarJanela(dialogo);
    }

    // ---------------------------------------------------------
    // DIÁLOGO DE REFEIÇÃO VAZIA
    // ---------------------------------------------------------

    private void mostrarDialogoVazio(String refeicao) {

        LinearLayout conteudo = criarConteudoDialogo();

        adicionarTitulo(conteudo, refeicao);

        adicionarTexto(
                conteudo,
                "Nenhum alimento registrado hoje.",
                CINZA,
                15,
                false
        );

        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setView(conteudo)
                .create();

        TextView fechar = criarBotao("FECHAR", true);

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(46)
                );

        parametros.setMargins(0, dp(15), 0, 0);

        conteudo.addView(fechar, parametros);

        fechar.setOnClickListener(v -> dialogo.dismiss());

        dialogo.show();
        personalizarJanela(dialogo);
    }

    // ---------------------------------------------------------
    // COMPONENTES VISUAIS
    // ---------------------------------------------------------

    private LinearLayout criarConteudoDialogo() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        layout.setPadding(
                dp(22),
                dp(22),
                dp(22),
                dp(18)
        );

        layout.setBackground(criarFundo(
                BRANCO,
                VERDE,
                18,
                2
        ));

        return layout;
    }

    private void adicionarTitulo(
            LinearLayout layout,
            String titulo
    ) {
        TextView texto = criarTexto(
                titulo,
                VERDE_ESCURO,
                21,
                true
        );

        texto.setPadding(0, 0, 0, dp(8));
        layout.addView(texto);
    }

    private void adicionarTexto(
            LinearLayout layout,
            String mensagem,
            int cor,
            int tamanho,
            boolean negrito
    ) {
        TextView texto = criarTexto(
                mensagem,
                cor,
                tamanho,
                negrito
        );

        texto.setPadding(0, dp(5), 0, dp(5));
        layout.addView(texto);
    }

    private TextView criarTexto(
            String mensagem,
            int cor,
            int tamanho,
            boolean negrito
    ) {
        TextView texto = new TextView(this);

        texto.setText(mensagem);
        texto.setTextColor(cor);
        texto.setTextSize(tamanho);

        if (negrito) {
            texto.setTypeface(null, Typeface.BOLD);
        }

        return texto;
    }

    private TextView criarBotao(
            String titulo,
            boolean preenchido
    ) {
        TextView botao = criarTexto(
                titulo,
                preenchido ? Color.WHITE : getColor(R.color.bt_green_text),
                14,
                true
        );

        botao.setGravity(Gravity.CENTER);
        botao.setPadding(dp(12), dp(10), dp(12), dp(10));

        botao.setBackground(criarFundo(
                preenchido ? VERDE_ESCURO : BRANCO,
                VERDE_ESCURO,
                10,
                1
        ));

        return botao;
    }

    private GradientDrawable criarFundo(
            int corFundo,
            int corBorda,
            int raio,
            int larguraBorda
    ) {
        GradientDrawable fundo = new GradientDrawable();

        fundo.setColor(corFundo);
        fundo.setCornerRadius(dp(raio));

        if (larguraBorda > 0) {
            fundo.setStroke(dp(larguraBorda), corBorda);
        }

        return fundo;
    }

    private void personalizarJanela(AlertDialog dialogo) {
        if (dialogo.getWindow() != null) {
            dialogo.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );
        }
    }

    private int dp(float valor) {
        return (int) (valor * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    // ---------------------------------------------------------
    // REMOÇÃO NO BANCO DE DADOS
    // ---------------------------------------------------------

    private void removerPorcao(ItemPorcao item) {

        final int usuario = SessaoUsuario.atual();

        new Thread(() -> {
            try {
                RegistroAlimentarDAOHolder banco =
                        new RegistroAlimentarDAOHolder(
                                AppDatabase.getDatabase(getApplicationContext())
                        );

                RegistroAlimentar registro =
                        banco.buscar(usuario, item.registro.id);

                if (registro == null) {
                    runOnUiThread(() ->
                            avisar("Não foi possível encontrar o registro.")
                    );
                    return;
                }

                JSONArray porcoes = new JSONArray(registro.porcoesJson);

                if (item.indice < 0 || item.indice >= porcoes.length()) {
                    runOnUiThread(() ->
                            avisar("O alimento não foi encontrado. Atualize a tela.")
                    );
                    return;
                }

                porcoes.remove(item.indice);

                registro.porcoesJson = porcoes.toString();

                banco.substituir(registro);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()
                            || usuario != SessaoUsuario.atual()) {
                        return;
                    }

                    Toast.makeText(
                            this,
                            "Alimento removido com sucesso!",
                            Toast.LENGTH_SHORT
                    ).show();

                    carregarRefeicoes();
                });

            } catch (Exception erro) {
                android.util.Log.e(
                        "BalanceTech",
                        "Erro ao remover alimento",
                        erro
                );

                runOnUiThread(() ->
                        avisar("Não foi possível remover o alimento.")
                );
            }
        }, "balance-remover-alimento").start();
    }

    private static class RegistroAlimentarDAOHolder {

        private final AppDatabase banco;

        RegistroAlimentarDAOHolder(AppDatabase banco) {
            this.banco = banco;
        }

        RegistroAlimentar buscar(int usuarioId, String id) {
            return banco.registroAlimentarDao().buscarPorId(usuarioId, id);
        }

        void substituir(RegistroAlimentar registro) {
            banco.registroAlimentarDao().substituir(registro);
        }
    }

    private void avisar(String mensagem) {
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
    }

    private void atualizarFotoPerfil() {
        int usuarioId = SessaoUsuario.atual();

        FotoPerfil.carregar(
                this,
                usuarioId,
                btnPerfilRefeicoes,
                R.drawable.ic_perfil_grande
        );
    }


}
