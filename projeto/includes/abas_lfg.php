<?php
// abas da página lfg/anuncios, os convites agora estão na pasta jogadores
// usa o $abaAtual
?>
<nav class="abas">
    <?php foreach (Lfg::ABAS as $chave => $nome): ?>
        <a href="<?= BASE_URL ?>/projeto/index.php?p=lfg/anuncios&amp;aba=<?= $chave ?>" class="<?= $abaAtual === $chave ? 'ativo' : '' ?>"><?= $nome ?></a>
    <?php endforeach; ?>
</nav>
