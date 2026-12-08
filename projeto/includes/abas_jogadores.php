<?php
// abas das páginas jogadores/procurar e jogadores/convites
// usa o $abaAtual
$avisosConvites = contarAvisos();
?>
<nav class="abas">
    <a href="<?= BASE_URL ?>/projeto/index.php?p=jogadores/procurar" class="<?= $abaAtual === 'procurar' ? 'ativo' : '' ?>">Procurar</a>
    <a href="<?= BASE_URL ?>/projeto/index.php?p=jogadores/convites" class="<?= $abaAtual === 'convites' ? 'ativo' : '' ?>">
        Convites
        <?php if ($avisosConvites > 0): ?>
            <span class="contador"><?= $avisosConvites ?></span>
        <?php endif; ?>
    </a>
</nav>
