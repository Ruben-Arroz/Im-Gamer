<?php
// esta página só abre pelo index.php
if (!defined('PELO_INDEX')) {
    exit;
}

$aba = (filter_input(INPUT_GET, 'aba', FILTER_UNSAFE_RAW) ?? '') === 'breve' ? 'breve' : 'recentes';
$periodo = (int) filter_input(INPUT_GET, 'periodo', FILTER_VALIDATE_INT);
if (!isset(Catalogo::PERIODOS[$periodo])) {
    $periodo = 90;
}
$ordem = (filter_input(INPUT_GET, 'ordem', FILTER_UNSAFE_RAW) ?? '') === 'data' ? 'data' : 'popularidade';
$plataformasEscolhidas = array_map('intval', (filter_input(INPUT_GET, 'plataforma', FILTER_UNSAFE_RAW, FILTER_REQUIRE_ARRAY) ?: []));
$generosEscolhidos = array_map('intval', (filter_input(INPUT_GET, 'genero', FILTER_UNSAFE_RAW, FILTER_REQUIRE_ARRAY) ?: []));

$tituloPagina = 'Lançamentos';
?>

<!-- a chave da rawg tem de ir para o browser porque é ele que faz os pedidos -->
<section class="catalogo pagina-larga" id="lancamentos"
    data-base="<?= BASE_URL ?>"
    data-chave="<?= htmlspecialchars(RAWG_API_KEY) ?>"
    data-generos='<?= htmlspecialchars(json_encode(Catalogo::GENEROS_INGLES), ENT_QUOTES) ?>'>

    <div class="biblioteca-topo">
        <div>
            <h1>Lançamentos</h1>
            <p class="texto-dim" id="lancamentos-resumo">Jogos de todas as plataformas</p>
        </div>
        <button type="button" id="botao-filtros" class="botao-filtros">Filtros</button>
    </div>

    <nav class="abas">
        <a href="?p=jogos/lancamentos&amp;aba=recentes" class="<?= $aba === 'recentes' ? 'ativo' : '' ?>">Acabados de sair</a>
        <a href="?p=jogos/lancamentos&amp;aba=breve" class="<?= $aba === 'breve' ? 'ativo' : '' ?>">Em breve</a>
    </nav>

    <div class="biblioteca-corpo">
        <aside id="filtros" class="filtros-biblioteca">
            <form method="get">
                <input type="hidden" name="p" value="jogos/lancamentos">
                <input type="hidden" name="aba" value="<?= $aba ?>">

                <div class="filtro-grupo">
                    <label for="q" class="filtro-titulo">Pesquisar</label>
                    <input type="text" id="q" name="q" value="<?= htmlspecialchars($_GET['q'] ?? '') ?>" placeholder="Nome do jogo">
                </div>

                <div class="filtro-grupo">
                    <label for="ordem" class="filtro-titulo">Ordenar por</label>
                    <select id="ordem" name="ordem">
                        <option value="popularidade" <?= $ordem === 'popularidade' ? 'selected' : '' ?>>Popularidade</option>
                        <option value="data" <?= $ordem === 'data' ? 'selected' : '' ?>>Data de lançamento</option>
                    </select>
                </div>

                <div class="filtro-grupo">
                    <p class="filtro-titulo"><?= $aba === 'breve' ? 'Lançam nos próximos' : 'Lançados nos últimos' ?></p>
                    <?php foreach (Catalogo::PERIODOS as $dias => $nome): ?>
                        <label class="opcao">
                            <input type="radio" name="periodo" value="<?= $dias ?>" <?= $periodo === $dias ? 'checked' : '' ?>>
                            <?= $nome ?>
                        </label>
                    <?php endforeach; ?>
                </div>

                <div class="filtro-grupo">
                    <p class="filtro-titulo">Plataforma</p>
                    <?php foreach (Catalogo::PLATAFORMAS as $id => $nome): ?>
                        <label class="opcao">
                            <input type="checkbox" name="plataforma[]" value="<?= $id ?>" <?= in_array($id, $plataformasEscolhidas) ? 'checked' : '' ?>>
                            <?= $nome ?>
                        </label>
                    <?php endforeach; ?>
                </div>

                <div class="filtro-grupo">
                    <p class="filtro-titulo">Géneros</p>
                    <?php foreach (Catalogo::GENEROS as $id => $nome): ?>
                        <label class="opcao">
                            <input type="checkbox" name="genero[]" value="<?= $id ?>" <?= in_array($id, $generosEscolhidos) ? 'checked' : '' ?>>
                            <?= $nome ?>
                        </label>
                    <?php endforeach; ?>
                </div>

                <button type="submit">Aplicar filtros</button>
                <a class="filtro-limpar" href="<?= BASE_URL ?>/projeto/index.php?p=jogos/lancamentos&amp;aba=<?= $aba ?>">Limpar filtros</a>
            </form>
        </aside>

        <div class="biblioteca-resultados">
            <p id="lancamentos-aviso" class="texto-dim"></p>
            <div id="lancamentos-lista" class="grelha-jogos"></div>
            <nav id="paginacao" class="paginacao"></nav>
            <p class="fonte">Dados de jogos da <a href="https://rawg.io" target="_blank" rel="noopener">RAWG</a>.</p>
        </div>
    </div>
</section>

<script src="<?= BASE_URL ?>/projeto/assets/js/biblioteca.js?v=1"></script>
<script src="<?= BASE_URL ?>/projeto/assets/js/cartoes.js?v=7"></script>
<script src="<?= BASE_URL ?>/projeto/assets/js/lancamentos.js?v=5"></script>
