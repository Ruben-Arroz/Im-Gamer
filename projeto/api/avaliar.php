<?php
// avaliar um jogo pela app (com acao=apagar tira a avaliação)
require_once __DIR__ . '/../includes/api.php';

soPost();
$eu = utilizadorDaApp();

$jogo = Jogo::buscarPorId((int) filter_input(INPUT_POST, 'jogo_id', FILTER_VALIDATE_INT));
if (!$jogo) {
    erro('Este jogo não existe.');
}

if (filter_input(INPUT_POST, 'acao', FILTER_UNSAFE_RAW) === 'apagar') {
    Avaliacoes::apagar($eu, $jogo['id']);
    responder(['ok' => true]);
}

$pontuacao = (int) filter_input(INPUT_POST, 'pontuacao', FILTER_VALIDATE_INT);
$comentario = trim(filter_input(INPUT_POST, 'comentario', FILTER_UNSAFE_RAW) ?? '');

if ($pontuacao < 1 || $pontuacao > 5) {
    erro('Escolhe de 1 a 5 estrelas.');
}

if (mb_strlen($comentario) > 1000) {
    erro('O comentário pode ter no máximo 1000 letras.');
}

Avaliacoes::guardar($eu, $jogo['id'], $pontuacao, $comentario === '' ? null : $comentario);

responder(['ok' => true]);
