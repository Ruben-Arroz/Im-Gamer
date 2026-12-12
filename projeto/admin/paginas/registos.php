<?php
// esta página só abre pelo index.php
if (!defined('PELO_INDEX')) {
    exit;
}

$tipo = filter_input(INPUT_GET, 'tipo', FILTER_UNSAFE_RAW);
if (!isset(Registos::TIPOS[$tipo])) {
    $tipo = null;
}
$soErros = isset($_GET['erros']);
$pagina = max(1, (int) (filter_input(INPUT_GET, 'pagina', FILTER_VALIDATE_INT) ?? 1));

$resultado = Registos::listar($tipo, $soErros, $pagina);
$totalPaginas = max(1, (int) ceil($resultado['total'] / Registos::POR_PAGINA));

$tituloPagina = 'Administração';
?>

<section class="admin">
    <?php require __DIR__ . '/../../includes/abas_admin.php'; ?>

    <p class="texto-dim">As contas que se atualizaram sozinhas (ou não), as taxas de câmbio e os lançamentos de cada dia, e os pedidos às APIs que falharam. Ficam só os últimos <?= Registos::MAXIMO ?>, e a mesma coisa na mesma hora conta como uma linha.</p>

    <form method="get" class="filtros-lfg">
        <input type="hidden" name="p" value="registos">
        <select name="tipo" onchange="this.form.submit()" aria-label="Tipo de registo">
            <option value="">Todos</option>
            <?php foreach (Registos::TIPOS as $chave => $nome): ?>
                <option value="<?= $chave ?>" <?= $tipo === $chave ? 'selected' : '' ?>><?= $nome ?></option>
            <?php endforeach; ?>
        </select>
        <label class="opcao"><input type="checkbox" name="erros" onchange="this.form.submit()" <?= $soErros ? 'checked' : '' ?>> Só erros</label>
    </form>

    <p class="texto-dim lfg-total"><?= $resultado['total'] == 1 ? '1 registo' : $resultado['total'] . ' registos' ?></p>

    <ul class="lista-admin">
        <?php foreach ($resultado['linhas'] as $registo): ?>
            <li>
                <div class="admin-dados">
                    <span>
                        <?= $registo['sucesso'] ? 'Correu bem' : 'Erro' ?>
                        · <?= htmlspecialchars($registo['origem']) ?>
                        <?php if ($registo['vezes'] > 1): ?>
                            · <?= $registo['vezes'] ?> vezes
                        <?php endif; ?>
                    </span>
                    <span class="texto-dim">
                        <?= Registos::TIPOS[$registo['tipo']] ?? $registo['tipo'] ?>
                        · <?= (new DateTime($registo['data']))->format('d/m/Y H:i') ?>
                    </span>
                    <p class="admin-texto"><?= htmlspecialchars($registo['mensagem']) ?></p>
                </div>
            </li>
        <?php endforeach; ?>
    </ul>

    <?php if (!$resultado['linhas']): ?>
        <p class="texto-dim">Ainda não há registos.</p>
    <?php endif; ?>

    <?php require __DIR__ . '/../../includes/paginacao.php'; ?>
</section>
