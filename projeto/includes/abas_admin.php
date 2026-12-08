<?php
// precisa do $erro e do $p que vem do admin/index.php. o aviso de sucesso vem da sessão e só aparece uma vez
$avisoAdmin = $_SESSION['aviso_admin'] ?? null;
unset($_SESSION['aviso_admin']);
?>
<h1>Administração</h1>

<nav class="abas">
    <?php foreach (Admin::ABAS as $chave => $nome): ?>
        <a href="<?= BASE_URL ?>/projeto/admin/index.php?p=<?= $chave ?>" class="<?= $p === $chave ? 'ativo' : '' ?>"><?= $nome ?></a>
    <?php endforeach; ?>
</nav>

<?php if ($erro): ?>
    <p class="aviso aviso-erro"><?= htmlspecialchars($erro) ?></p>
<?php endif; ?>

<?php if ($avisoAdmin): ?>
    <p class="aviso aviso-sucesso"><?= htmlspecialchars($avisoAdmin) ?></p>
<?php endif; ?>
