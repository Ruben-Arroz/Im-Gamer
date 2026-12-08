<?php
// todas as páginas do site abrem por aqui, por exemplo index.php?p=jogos/jogo&id=3
require_once __DIR__ . '/includes/inicio.php';

// as páginas da pasta paginas/ veem isto e sabem que vieram pelo index
define('PELO_INDEX', true);

// só estas páginas podem ser abertas, assim ninguém consegue pedir outro ficheiro qualquer
const PAGINAS = [
    'inicio' => 'paginas/inicio.php',
    'jogos/catalogo' => 'paginas/jogos/catalogo.php',
    'jogos/lancamentos' => 'paginas/jogos/lancamentos.php',
    'jogos/jogo' => 'paginas/jogos/jogo.php',
    'perfil/perfil' => 'paginas/perfil/perfil.php',
    'perfil/biblioteca' => 'paginas/perfil/biblioteca.php',
    'perfil/desejos' => 'paginas/perfil/desejos.php',
    'perfil/estatisticas' => 'paginas/perfil/estatisticas.php',
    'conta/login' => 'paginas/conta/login.php',
    'conta/registo' => 'paginas/conta/registo.php',
    'conta/logout' => 'paginas/conta/logout.php',
    'conta/definicoes' => 'paginas/conta/definicoes.php',
    'conta/editar_perfil' => 'paginas/conta/editar_perfil.php',
    'contas/contas' => 'paginas/contas/contas.php',
    'contas/jogos_manuais' => 'paginas/contas/jogos_manuais.php',
    'lfg/anuncios' => 'paginas/lfg/anuncios.php',
    'lfg/criar' => 'paginas/lfg/criar.php',
    'lfg/anuncio' => 'paginas/lfg/anuncio.php',
    'jogadores/procurar' => 'paginas/jogadores/procurar.php',
    'jogadores/convidar' => 'paginas/jogadores/convidar.php',
    'jogadores/convites' => 'paginas/jogadores/convites.php',
];

$p = filter_input(INPUT_GET, 'p', FILTER_UNSAFE_RAW) ?? 'inicio';

if (!isset(PAGINAS[$p])) {
    require __DIR__ . '/404.php';
    exit;
}

// a página corre primeiro e o html dela fica guardado
// assim ainda pode mudar o título ou fazer irPara() depois de um formulário
ob_start();
require __DIR__ . '/' . PAGINAS[$p];
$conteudo = ob_get_clean();

require __DIR__ . '/includes/header.php';
echo $conteudo;
require __DIR__ . '/includes/footer.php';
