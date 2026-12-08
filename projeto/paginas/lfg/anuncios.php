<?php
// esta página só abre pelo index.php
if (!defined('PELO_INDEX')) {
    exit;
}

Auth::exigirSessao();

const POR_PAGINA = 24;

$utilizadorId = (int) $_SESSION['utilizador_id'];
$plataformas = Jogo::plataformas();

// filtros do url, validados contra as listas
$abaAtual = escolhaGet('aba', Lfg::ABAS, 'proximos');
$plataformaId = (int) filter_input(INPUT_GET, 'plataforma', FILTER_VALIDATE_INT);

$filtros = [
    'jogo' => mb_substr(trim(filter_input(INPUT_GET, 'jogo', FILTER_UNSAFE_RAW) ?? ''), 0, 100),
    'plataforma' => in_array($plataformaId, array_column($plataformas, 'id')) ? $plataformaId : 0,
    'ordem' => escolhaGet('ordem', Lfg::ORDENS, 'recentes'),
    // o "só com vagas" vem ligado por defeito, o campo escondido "filtrado" diz se o formulário já foi usado
    'vagas' => isset($_GET['filtrado']) ? isset($_GET['vagas']) : true,
];
$comFiltros = $filtros['jogo'] !== '' || $filtros['plataforma'] || $filtros['ordem'] !== 'recentes' || !$filtros['vagas'];
$sugestoes = Lfg::jogosComAnuncios();

$pagina = max(1, (int) (filter_input(INPUT_GET, 'pagina', FILTER_VALIDATE_INT) ?? 1));
$resultado = Lfg::pesquisar($abaAtual, $filtros, $utilizadorId, $pagina, POR_PAGINA);
$totalPaginas = max(1, (int) ceil($resultado['total'] / POR_PAGINA));

$tituloPagina = 'LFG';
?>

<section class="lfg pagina-larga">
    <div class="lfg-topo">
        <h1>LFG</h1>
        <a class="botao-principal" href="<?= BASE_URL ?>/projeto/index.php?p=lfg/criar">Criar anúncio</a>
    </div>

    <?php require __DIR__ . '/../../includes/abas_lfg.php'; ?>

    <form method="get" class="filtros-lfg">
        <input type="hidden" name="p" value="lfg/anuncios">
        <input type="hidden" name="aba" value="<?= $abaAtual ?>">
        <input type="hidden" name="filtrado" value="1">

        <div class="pesquisa-lfg">
            <input type="search" name="jogo" list="jogos-lfg" value="<?= htmlspecialchars($filtros['jogo']) ?>" placeholder="Procurar jogo" aria-label="Procurar jogo">
            <button type="submit">Procurar</button>
        </div>
        <datalist id="jogos-lfg">
            <?php foreach ($sugestoes as $nomeJogo): ?>
                <option value="<?= htmlspecialchars($nomeJogo) ?>">
            <?php endforeach; ?>
        </datalist>

        <select name="plataforma" aria-label="Plataforma" onchange="this.form.submit()">
            <option value="0">Todas as plataformas</option>
            <?php foreach ($plataformas as $plataforma): ?>
                <option value="<?= $plataforma['id'] ?>" <?= $filtros['plataforma'] === (int) $plataforma['id'] ? 'selected' : '' ?>><?= htmlspecialchars($plataforma['nome']) ?></option>
            <?php endforeach; ?>
        </select>

        <?php if ($abaAtual === 'proximos'): ?>
            <select name="ordem" aria-label="Ordenar por" onchange="this.form.submit()">
                <?php foreach (Lfg::ORDENS as $chave => $ordem): ?>
                    <option value="<?= $chave ?>" <?= $filtros['ordem'] === $chave ? 'selected' : '' ?>><?= $ordem[0] ?></option>
                <?php endforeach; ?>
            </select>
        <?php endif; ?>

        <label class="opcao"><input type="checkbox" name="vagas" onchange="this.form.submit()" <?= $filtros['vagas'] ? 'checked' : '' ?>> Só com vagas</label>

        <?php if ($comFiltros): ?>
            <a class="link-discreto" href="<?= BASE_URL ?>/projeto/index.php?p=lfg/anuncios&amp;aba=<?= $abaAtual ?>">Limpar filtros</a>
        <?php endif; ?>
    </form>

    <?php if ($resultado['total'] > 0): ?>
        <p class="texto-dim lfg-total"><?= $resultado['total'] == 1 ? '1 anúncio' : $resultado['total'] . ' anúncios' ?></p>
    <?php endif; ?>

    <?php if (!$resultado['anuncios']): ?>
        <p class="texto-dim">
            <?php if ($comFiltros): ?>
                Nenhum anúncio com estes filtros.
            <?php elseif ($abaAtual === 'meus'): ?>
                Ainda não criaste nem entraste em nenhum anúncio.
            <?php else: ?>
                Não há anúncios para já. <a href="<?= BASE_URL ?>/projeto/index.php?p=lfg/criar">Cria o primeiro</a>.
            <?php endif; ?>
        </p>
    <?php endif; ?>

    <div class="grelha-jogos">
        <?php foreach ($resultado['anuncios'] as $anuncio): ?>
            <?php $estado = Lfg::estado($anuncio); ?>
            <a class="cartao-jogo <?= Lfg::expirado($anuncio) ? 'cartao-passado' : '' ?>" href="<?= BASE_URL ?>/projeto/index.php?p=lfg/anuncio&amp;id=<?= $anuncio['id'] ?>">
                <?php if ($anuncio['imagem_capa']): ?>
                    <img src="<?= htmlspecialchars($anuncio['imagem_capa']) ?>" alt="" loading="lazy">
                <?php else: ?>
                    <p class="cartao-sem-imagem">sem imagem</p>
                <?php endif; ?>
                <p class="cartao-titulo"><?= htmlspecialchars($anuncio['jogo']) ?></p>
                <p class="cartao-loja">
                    <?= htmlspecialchars($anuncio['plataforma'] ?? 'Qualquer plataforma') ?>
                    · de <?= htmlspecialchars($anuncio['nome_utilizador']) ?>
                </p>
                <p class="cartao-loja">No ar até <?= formatarDia($anuncio['data_fim']) ?></p>
                <p class="cartao-precos"><strong><?= $estado ?></strong></p>
            </a>
        <?php endforeach; ?>
    </div>

    <?php require __DIR__ . '/../../includes/paginacao.php'; ?>
</section>
