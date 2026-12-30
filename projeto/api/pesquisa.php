<?php
require_once __DIR__ . '/../includes/api.php';

$eu = utilizadorDaApp();
$texto = mb_substr(trim(filter_input(INPUT_GET, 'q', FILTER_UNSAFE_RAW) ?? ''), 0, 100);

if (mb_strlen($texto) < 2) {
    responder(['jogadores' => [], 'jogos' => []]);
}

$jogadores = [];
foreach (Utilizador::pesquisar($texto, $eu, 10) as $jogador) {
    $jogadores[] = [
        'id' => (int) $jogador['id'],
        'nome' => $jogador['nome_utilizador'],
        'foto' => enderecoUpload($jogador['foto_perfil']),
    ];
}

$jogos = [];
foreach (Jogo::pesquisarNome($texto, 20) as $jogo) {
    $jogos[] = [
        'id' => (int) $jogo['id'],
        'nome' => $jogo['nome'],
        'imagem' => $jogo['imagem_capa'],
    ];
}

responder(['jogadores' => $jogadores, 'jogos' => $jogos]);
