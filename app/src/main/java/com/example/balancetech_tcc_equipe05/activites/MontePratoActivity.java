package com.example.balancetech_tcc_equipe05.activites;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.balancetech_tcc_equipe05.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.UUID;

public class MontePratoActivity extends AppCompatActivity {

    private static final String ESTADO_ID = "alimentacao.id";
    private static final String ESTADO_HORARIO = "alimentacao.horario";

    private static final int VERDE = Color.rgb(87, 144, 92);
    private static final int VERDE_ESCURO = Color.rgb(53, 107, 67);
    private int VERDE_CLARO;
    private int PRETO;
    private int CINZA;
    private int CINZA_BORDA;
    private int BRANCO;

    private final ArrayList<Bundle> porcoes = new ArrayList<>();
    private final View[] linhas = new View[Alimentacao.CATALOGO.length];

    private String idRegistro;
    private long horarioRegistro;
    private boolean confirmando;

    private TextView textoPrato;
    private TextView semResultados;
    private EditText pesquisa;

    private IntegracaoAlimentacao.Metas metas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        BRANCO = getColor(R.color.bt_surface);
        PRETO = getColor(R.color.bt_text);
        CINZA = getColor(R.color.bt_secondary);
        CINZA_BORDA = getColor(R.color.bt_border);
        VERDE_CLARO = getColor(R.color.bt_soft);

        setContentView(R.layout.activity_monte_prato);

        findViewById(R.id.btnMenu).setOnClickListener(v ->
                MenuActivity.abrir(this)
        );

        findViewById(R.id.btnPerfilMontePrato).setOnClickListener(v ->
                startActivity(new Intent(this, PerfilActivity.class))
        );

        if (savedInstanceState != null) {
            ArrayList<Bundle> rascunho =
                    savedInstanceState.getParcelableArrayList(
                            Alimentacao.EXTRA_PORCOES
                    );

            if (rascunho != null) {
                porcoes.addAll(rascunho);
            }

            idRegistro = savedInstanceState.getString(ESTADO_ID);
            horarioRegistro = savedInstanceState.getLong(ESTADO_HORARIO);
        }

        pesquisa = findViewById(R.id.edtPesquisa);
        textoPrato = findViewById(R.id.txtPratoAtual);
        semResultados = findViewById(R.id.txtSemAlimentos);

        LinearLayout lista = findViewById(R.id.listaAlimentos);

        for (int i = 0; i < Alimentacao.CATALOGO.length; i++) {
            Alimentacao.Alimento alimento = Alimentacao.CATALOGO[i];

            View linha = getLayoutInflater().inflate(
                    R.layout.item_alimento,
                    lista,
                    false
            );

            TextView nome = linha.findViewById(R.id.txtNomeAlimento);
            nome.setText(alimento.nome);

            View botao = linha.findViewById(R.id.btnAdicionarAlimento);
            botao.setContentDescription("Adicionar " + alimento.nome);
            botao.setOnClickListener(v -> pedirPeso(alimento));

            // Cartões brancos com bordas cinza-claro
            linha.setBackground(criarFundo(
                    BRANCO,
                    CINZA_BORDA,
                    13,
                    1
            ));

            linha.setPadding(dp(12), dp(7), dp(10), dp(7));

            LinearLayout.LayoutParams parametros =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            parametros.setMargins(0, dp(5), 0, dp(5));

            lista.addView(linha, parametros);

            linhas[i] = linha;
        }

        pesquisa.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after
            ) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count
            ) {
                filtrar(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnTare).setOnClickListener(v -> tararBalanca());
        findViewById(R.id.btnPronto).setOnClickListener(v -> revisarPrato());

        filtrar(pesquisa.getText().toString());
        atualizarPrato();
    }

    @Override
    protected void onResume() {
        super.onResume();

        metas = null;

        MetasPerfil.carregar(this, carregadas -> {
            if (!isFinishing() && !isDestroyed()) {
                metas = carregadas;
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        outState.putParcelableArrayList(Alimentacao.EXTRA_PORCOES, porcoes);
        outState.putString(ESTADO_ID, idRegistro);
        outState.putLong(ESTADO_HORARIO, horarioRegistro);
    }

    private void filtrar(String texto) {
        boolean encontrou = false;

        for (int i = 0; i < linhas.length; i++) {
            boolean exibir = Alimentacao.corresponde(
                    Alimentacao.CATALOGO[i].nome,
                    texto
            );

            linhas[i].setVisibility(exibir ? View.VISIBLE : View.GONE);
            encontrou |= exibir;
        }

        semResultados.setVisibility(
                encontrou ? View.GONE : View.VISIBLE
        );
    }

    private void tararBalanca() {
        IntegracaoAlimentacao integracao =
                IntegracaoAlimentacao.de(getApplication());

        boolean aceitou = integracao != null
                && integracao.solicitarTara();

        avisar(aceitou
                ? "Tara solicitada. Aguarde uma nova leitura estável."
                : "Balança indisponível. Você pode digitar o peso.");
    }

    // ---------------------------------------------------------
    // ADICIONAR ALIMENTO E INFORMAR PESO
    // ---------------------------------------------------------

    private void pedirPeso(Alimentacao.Alimento alimento) {
        if (confirmando) return;

        BalanceApplication app = (BalanceApplication) getApplication();

        EditText peso = new EditText(this);
        peso.setHint("Ex.: 150");
        peso.setSingleLine();
        peso.setTextSize(17);
        peso.setTextColor(PRETO);
        peso.setHintTextColor(CINZA);
        peso.setPadding(dp(12), dp(12), dp(12), dp(12));
        peso.setBackground(criarFundo(VERDE_CLARO, VERDE, 10, 1));
        peso.setBackgroundTintList(null);
        peso.setInputType(
                InputType.TYPE_CLASS_NUMBER
                        | InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        LinearLayout campos = criarConteudoDialogo();

        adicionarTitulo(campos, alimento.nome);

        adicionarTexto(
                campos,
                app.emSimulacao()
                        ? "SIMULAÇÃO: digite o peso para testar o registro."
                        : "Digite o peso ou use uma leitura estável da balança.",
                CINZA,
                14,
                false
        );

        adicionarTexto(campos, "Peso em gramas", getColor(R.color.bt_green_text), 14, true);

        campos.addView(peso);

        TextView previa = criarTexto("", getColor(R.color.bt_green_text), 14, true);
        previa.setPadding(0, dp(12), 0, dp(4));
        campos.addView(previa);

        peso.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after
            ) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count
            ) {
                double gramas = lerGramas(s);

                if (!Alimentacao.positivo(gramas)) {
                    previa.setText("");
                    return;
                }

                Alimentacao.Totais totais = new Alimentacao.Totais();

                totais.somar(Collections.singletonList(
                        alimento.porcao(gramas, false)
                ));

                previa.setText(
                        totais.resumo()
                                + (metas == null
                                ? ""
                                : totais.compararComMetas(metas))
                );
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setView(campos)
                .setNegativeButton("Cancelar", null)
                .setNeutralButton("Usar balança", null)
                .setPositiveButton("Adicionar", null)
                .create();

        dialogo.setOnShowListener(ignorado -> {

            dialogo.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {
                        double gramas = lerGramas(peso.getText());

                        if (!Alimentacao.positivo(gramas)) {
                            peso.setError(
                                    "Digite um peso válido, maior que zero"
                            );
                            return;
                        }

                        adicionarPorcao(alimento, gramas, false);
                        dialogo.dismiss();
                    });

            dialogo.getButton(AlertDialog.BUTTON_NEUTRAL)
                    .setOnClickListener(v -> {

                        if (app.emSimulacao()) {
                            double gramas = lerGramas(peso.getText());

                            if (!Alimentacao.positivo(gramas) || gramas > 5000) {
                                peso.setError(
                                        "Simulação: informe um peso maior que zero e até 5000 g"
                                );
                                return;
                            }

                            app.simular(gramas);
                            adicionarPorcao(alimento, gramas, false);
                            dialogo.dismiss();
                            return;
                        }

                        Double gramas = app.pesoEstavelGramas();

                        if (gramas == null
                                || !Alimentacao.positivo(gramas)) {
                            peso.setError(
                                    "Sem peso estável. Confira a conexão ou digite o peso."
                            );
                            return;
                        }

                        adicionarPorcao(alimento, gramas, true);
                        dialogo.dismiss();
                    });
        });

        dialogo.show();
        estilizarDialogo(dialogo);
    }

    private double lerGramas(CharSequence texto) {
        try {
            return Double.parseDouble(
                    texto.toString().trim().replace(',', '.')
            );
        } catch (NumberFormatException erro) {
            return Double.NaN;
        }
    }

    private void adicionarPorcao(
            Alimentacao.Alimento alimento,
            double gramas,
            boolean pesoDaBalanca
    ) {
        if (confirmando) return;

        porcoes.add(alimento.porcao(gramas, pesoDaBalanca));
        idRegistro = null;
        horarioRegistro = 0;
        atualizarPrato();
    }

    private void atualizarPrato() {
        Alimentacao.Totais totais = new Alimentacao.Totais();
        totais.somar(porcoes);

        textoPrato.setText(String.format(
                Alimentacao.PT_BR,
                "Porções no prato: %d · %s kcal",
                porcoes.size(),
                Alimentacao.numero(totais.kcal)
        ));
    }

    // ---------------------------------------------------------
    // RESUMO DO PRATO
    // ---------------------------------------------------------

    private void revisarPrato() {
        if (confirmando) return;

        if (porcoes.isEmpty()) {
            avisar("Adicione um alimento ao prato");
            return;
        }

        Alimentacao.Totais totais = new Alimentacao.Totais();

        totais.somar(porcoes);

        StringBuilder resumo = new StringBuilder();

        for (Bundle porcao : porcoes) {
            resumo.append(Alimentacao.descricao(porcao))
                    .append(porcao.getBoolean("pesoDaBalanca")
                            ? " • balança"
                            : " • digitado/simulado")
                    .append('\n');
        }

        resumo.append('\n').append(totais.resumo());

        if (metas != null) {
            resumo.append(totais.compararComMetas(metas));
        }

        String refeicao =
                getIntent().getStringExtra(Alimentacao.EXTRA_REFEICAO);

        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setTitle("Resumo do prato")
                .setMessage(resumo.toString())
                .setNegativeButton("Voltar", null)
                .setNeutralButton("Desfazer último", (d, botao) -> {
                    if (confirmando || porcoes.isEmpty()) return;

                    porcoes.remove(porcoes.size() - 1);
                    idRegistro = null;
                    horarioRegistro = 0;
                    atualizarPrato();
                })
                .setPositiveButton(
                        refeicao == null ? "Escolher refeição" : "Confirmar",
                        (d, botao) -> {
                            if (refeicao == null) {
                                escolherRefeicao();
                                return;
                            }

                            try {
                                confirmarPrato(
                                        Alimentacao.Refeicao.valueOf(refeicao),
                                        true
                                );
                            } catch (IllegalArgumentException erro) {
                                escolherRefeicao();
                            }
                        }
                )
                .create();

        dialogo.show();
        estilizarDialogo(dialogo);
    }

    // ---------------------------------------------------------
    // ESCOLHER REFEIÇÃO
    // ---------------------------------------------------------

    private void escolherRefeicao() {
        if (confirmando) return;

        Alimentacao.Refeicao[] refeicoes =
                Alimentacao.Refeicao.values();

        LinearLayout conteudo = criarConteudoDialogo();

        adicionarTitulo(conteudo, "Em qual refeição?");
        adicionarTexto(
                conteudo,
                "Escolha onde deseja registrar seu prato.",
                CINZA,
                14,
                false
        );

        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setView(conteudo)
                .create();

        for (Alimentacao.Refeicao refeicao : refeicoes) {
            TextView opcao = criarBotaoVisual(
                    refeicao.rotulo,
                    false
            );

            LinearLayout.LayoutParams parametros =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            dp(48)
                    );

            parametros.setMargins(0, dp(5), 0, dp(5));

            conteudo.addView(opcao, parametros);

            opcao.setOnClickListener(v -> {
                dialogo.dismiss();
                confirmarPrato(refeicao, false);
            });
        }

        TextView cancelar = criarBotaoVisual("CANCELAR", true);

        LinearLayout.LayoutParams parametrosCancelar =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(46)
                );

        parametrosCancelar.setMargins(0, dp(14), 0, 0);

        conteudo.addView(cancelar, parametrosCancelar);

        cancelar.setOnClickListener(v -> dialogo.dismiss());

        dialogo.show();
        estilizarDialogo(dialogo);
    }

    // ---------------------------------------------------------
    // SALVAR PRATO
    // ---------------------------------------------------------

    private void confirmarPrato(
            Alimentacao.Refeicao refeicao,
            boolean retornar
    ) {
        if (confirmando || porcoes.isEmpty()) return;

        final int usuario = SessaoUsuario.atual();

        if (usuario <= 0) {
            avisar("Entre novamente na sua conta para salvar.");
            return;
        }

        IntegracaoAlimentacao integracao =
                IntegracaoAlimentacao.de(getApplication());

        IntegracaoAlimentacao.Registros registros =
                integracao == null ? null : integracao.registrosAtuais();

        if (registros == null) {
            avisar(
                    "O serviço de registros está indisponível. O prato foi mantido."
            );
            return;
        }

        if (idRegistro == null) {
            idRegistro = UUID.randomUUID().toString();
            horarioRegistro = System.currentTimeMillis();
        }

        IntegracaoAlimentacao.Registro registro =
                new IntegracaoAlimentacao.Registro(
                        idRegistro + "-" + refeicao.name(),
                        refeicao.name(),
                        horarioRegistro,
                        porcoes
                );

        confirmando = true;

        LinearLayout progressoConteudo = criarConteudoDialogo();
        adicionarTitulo(progressoConteudo, "Salvando refeição...");
        adicionarTexto(
                progressoConteudo,
                "Aguarde enquanto registramos seus alimentos.",
                CINZA,
                14,
                false
        );

        AlertDialog progresso = new AlertDialog.Builder(this)
                .setView(progressoConteudo)
                .setCancelable(false)
                .create();

        progresso.show();
        estilizarDialogo(progresso);

        final int orientacaoAnterior = getRequestedOrientation();

        setRequestedOrientation(
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LOCKED
        );

        new Thread(() -> {
            boolean salvou;

            try {
                registros.salvar(registro);
                salvou = true;
            } catch (Exception erro) {
                android.util.Log.e(
                        "BalanceTech",
                        "Falha ao registrar refeição",
                        erro
                );
                salvou = false;
            }

            final boolean sucesso = salvou;

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;

                progresso.dismiss();
                confirmando = false;
                setRequestedOrientation(orientacaoAnterior);

                if (usuario != SessaoUsuario.atual()) {
                    avisar(
                            "A sessão mudou. Entre na conta correta para consultar os registros."
                    );
                    finish();
                    return;
                }

                if (sucesso) {
                    entregarPrato(refeicao, retornar);
                } else {
                    avisar(
                            "Falha ao salvar. Seu prato foi mantido. Tente novamente."
                    );
                }
            });
        }, "balance-tech-registro").start();
    }

    private void entregarPrato(
            Alimentacao.Refeicao refeicao,
            boolean retornar
    ) {
        Intent dados = new Intent();

        dados.putExtra(Alimentacao.EXTRA_REFEICAO, refeicao.name());
        dados.putParcelableArrayListExtra(
                Alimentacao.EXTRA_PORCOES,
                new ArrayList<>(porcoes)
        );

        if (retornar) {
            setResult(RESULT_OK, dados);
        } else {
            dados.setClass(this, RefeicoesActivity.class);
            dados.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );
            startActivity(dados);
        }

        finish();
    }

    // ---------------------------------------------------------
    // PERSONALIZAÇÃO VISUAL DOS DIÁLOGOS
    // ---------------------------------------------------------

    private LinearLayout criarConteudoDialogo() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        layout.setPadding(
                dp(22),
                dp(22),
                dp(22),
                dp(20)
        );

        layout.setBackground(criarFundo(BRANCO, VERDE, 18, 2));

        return layout;
    }

    private void adicionarTitulo(LinearLayout layout, String titulo) {
        TextView texto = criarTexto(
                titulo,
                VERDE_ESCURO,
                21,
                true
        );

        texto.setPadding(0, 0, 0, dp(10));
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

        texto.setPadding(0, dp(5), 0, dp(7));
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

    private TextView criarBotaoVisual(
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
            int largura
    ) {
        GradientDrawable fundo = new GradientDrawable();

        fundo.setColor(corFundo);
        fundo.setCornerRadius(dp(raio));

        if (largura > 0) {
            fundo.setStroke(dp(largura), corBorda);
        }

        return fundo;
    }

    private void estilizarDialogo(AlertDialog dialogo) {
        if (dialogo.getWindow() != null) {
            dialogo.getWindow().setBackgroundDrawable(
                    criarFundo(BRANCO, VERDE, 18, 2)
            );
        }

        int[] botoes = {
                AlertDialog.BUTTON_POSITIVE,
                AlertDialog.BUTTON_NEGATIVE,
                AlertDialog.BUTTON_NEUTRAL
        };

        for (int id : botoes) {
            if (dialogo.getButton(id) != null) {
                dialogo.getButton(id).setTextColor(getColor(R.color.bt_green_text));
                dialogo.getButton(id).setAllCaps(false);
                dialogo.getButton(id).setTypeface(null, Typeface.BOLD);
            }
        }
    }

    private int dp(float valor) {
        return (int) (valor * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private void avisar(String mensagem) {
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
    }
}
