<?php
// as páginas da administração abrem por aqui, por exemplo admin/index.php?p=utilizadores
require_once __DIR__ . '/../includes/inicio.php';

// quem não é admin vai para o início, assim fica feito num sítio só para as páginas todas
Admin::verificar();

define('PELO_INDEX', true);

const PAGINAS = [
    'resumo' => 'paginas/resumo.php',
    'utilizadores' => 'paginas/utilizadores.php',
    'lfg' => 'paginas/lfg.php',
    'avaliacoes' => 'paginas/avaliacoes.php',
    'jogos' => 'paginas/jogos.php',
    'registos' => 'paginas/registos.php',
];

$p = filter_input(INPUT_GET, 'p', FILTER_UNSAFE_RAW) ?? 'resumo';

if (!isset(PAGINAS[$p])) {
    require __DIR__ . '/../404.php';
    exit;
}

// igual ao index.php do site, a página corre primeiro e depois mete-se o header e o footer
ob_start();
require __DIR__ . '/' . PAGINAS[$p];
$conteudo = ob_get_clean();

require __DIR__ . '/../includes/header.php';
echo $conteudo;
require __DIR__ . '/../includes/footer.php';
