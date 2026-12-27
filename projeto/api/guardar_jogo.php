<?php
// guarda um jogo que o browser foi buscar à rawg (o servidor da UA não tem internet) e devolve o id
require_once __DIR__ . '/../includes/inicio.php';

header('Content-Type: application/json');

// vai sempre com o código 200 pq o IIS troca as respostas de erro pelas páginas dele
function responder(array $resposta): void
{
    echo json_encode($resposta);
    exit;
}

// não pede sessão porque a página do jogo também abre a quem não entrou
if ($_SERVER['REQUEST_METHOD'] !== 'POST' || !Auth::formularioValido()) {
    responder(['erro' => 'Sem permissão.']);
}

function texto(string $campo, int $maximo): ?string
{
    $valor = trim(filter_input(INPUT_POST, $campo, FILTER_UNSAFE_RAW) ?? '');
    return $valor === '' ? null : mb_substr($valor, 0, $maximo);
}

// jogos que a rawg não tem, ficam só com o que a cheapshark dá
if (filter_input(INPUT_POST, 'fonte', FILTER_UNSAFE_RAW) === 'cheapshark') {
    $nome = texto('nome', 255);
    $steam = (int) filter_input(INPUT_POST, 'steam', FILTER_VALIDATE_INT);

    if (!$nome) {
        responder(['erro' => 'Dados do jogo inválidos.']);
    }

    // só imagens por https
    $imagem = texto('imagem', 255);
    if ($imagem && !str_starts_with($imagem, 'https://')) {
        $imagem = null;
    }

    $id = Jogo::procurar(0, '', $steam, $nome) ?? Jogo::guardarSimples($nome, $imagem, $steam ?: null);
    responder(['id' => $id]);
}

$rawgId = (int) filter_input(INPUT_POST, 'rawg_id', FILTER_VALIDATE_INT);
$nome = texto('nome', 255);
$slug = texto('slug', 255);

if ($rawgId <= 0 || !$nome || !$slug || !preg_match('/^[a-z0-9-]+$/', $slug)) {
    responder(['erro' => 'Dados do jogo inválidos.']);
}

// só aceita imagens da própria rawg
$imagem = texto('imagem', 255);
if ($imagem && !str_starts_with($imagem, 'https://media.rawg.io/')) {
    $imagem = null;
}

$lancamento = texto('lancamento', 10);
if ($lancamento && !preg_match('/^\d{4}-\d{2}-\d{2}$/', $lancamento)) {
    $lancamento = null;
}

$metacritic = (int) filter_input(INPUT_POST, 'metacritic', FILTER_VALIDATE_INT);

$generos = [];
foreach (array_slice(filter_input(INPUT_POST, 'generos', FILTER_UNSAFE_RAW, FILTER_REQUIRE_ARRAY) ?: [], 0, 10) as $genero) {
    if (is_string($genero) && trim($genero) !== '') {
        $generos[] = mb_substr(trim($genero), 0, 50);
    }
}

$plataformas = array_filter(array_slice(filter_input(INPUT_POST, 'plataformas', FILTER_UNSAFE_RAW, FILTER_REQUIRE_ARRAY) ?: [], 0, 20), 'is_string');

$dados = [
    'rawg_id' => $rawgId,
    'slug' => $slug,
    'steam' => (int) filter_input(INPUT_POST, 'steam', FILTER_VALIDATE_INT) ?: null,
    'imagem' => $imagem,
    'lancamento' => $lancamento,
    'descricao' => texto('descricao', 5000),
    'metacritic' => $metacritic >= 1 && $metacritic <= 100 ? $metacritic : null,
    'produtora' => texto('produtora', 255),
    'editora' => texto('editora', 255),
    'um_jogador' => filter_input(INPUT_POST, 'um_jogador', FILTER_UNSAFE_RAW) ? 1 : 0,
    'multijogador' => filter_input(INPUT_POST, 'multijogador', FILTER_UNSAFE_RAW) ? 1 : 0,
    'cooperativo' => filter_input(INPUT_POST, 'cooperativo', FILTER_UNSAFE_RAW) ? 1 : 0,
    'generos' => $generos,
    'plataformas' => $plataformas,
];

// se o jogo já existir (por exemplo vindo da steam) completa-se esse, senão cria-se um novo
$id = Jogo::procurar($rawgId, $slug, (int) $dados['steam'], $nome);

if ($id) {
    // o id da steam só é usado num jogo novo, para não ficar repetido noutra linha
    $dados['steam'] = null;
} else {
    $id = Jogo::guardarDaRawg($rawgId, $nome, $slug, $imagem, $lancamento);
}

Jogo::guardarDetalhesRawg($id, $dados);

responder(['id' => $id]);
