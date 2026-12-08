<?php
require_once __DIR__ . '/inicio.php';

// cada página define o seu título, a página inicial não define e fica só "I'm Gamer"
if (!isset($tituloPagina)) {
    $tituloPagina = "I'm Gamer";
}

$avisosConvites = contarAvisos();
?>
<!DOCTYPE html>
<html lang="pt-PT">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title><?= htmlspecialchars($tituloPagina) ?></title>
<link rel="icon" type="image/png" href="<?= BASE_URL ?>/projeto/assets/img/logos/versao3/logo_branco_fundo_preto.png">
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Press+Start+2P&family=Share+Tech+Mono&display=swap" rel="stylesheet">
<link rel="stylesheet" href="<?= BASE_URL ?>/common/style.css?v=2">
<link rel="stylesheet" href="<?= BASE_URL ?>/projeto/assets/css/site.css?v=39">
</head>
<body>

<header class="site-header">
    <a href="<?= BASE_URL ?>/projeto/index.php" class="logo">I'm Gamer</a>
    <nav>
        <a href="<?= BASE_URL ?>/projeto/index.php?p=jogos/catalogo">Catálogo</a>
        <a href="<?= BASE_URL ?>/projeto/index.php?p=jogos/lancamentos">Lançamentos</a>
        <a href="<?= BASE_URL ?>/projeto/index.php?p=lfg/anuncios">LFG</a>
        <a href="<?= BASE_URL ?>/projeto/index.php?p=jogadores/procurar">
            Jogadores
            <?php if ($avisosConvites > 0): ?>
                <span class="contador" title="Convites e avisos por ver"><?= $avisosConvites ?></span>
            <?php endif; ?>
        </a>
        <?php if (Auth::admin()): ?>
            <a href="<?= BASE_URL ?>/projeto/admin/index.php?p=resumo">Admin</a>
        <?php endif; ?>
        <?php if (Auth::autenticado()): ?>
            <a href="<?= BASE_URL ?>/projeto/index.php?p=perfil/perfil">Perfil</a>
            <a href="<?= BASE_URL ?>/projeto/index.php?p=conta/logout">Sair</a>
        <?php else: ?>
            <a href="<?= BASE_URL ?>/projeto/index.php?p=conta/login">Entrar</a>
            <a href="<?= BASE_URL ?>/projeto/index.php?p=conta/registo">Registar</a>
        <?php endif; ?>
    </nav>
</header>

<main>