<?php
// login da app, devolve um token
require_once __DIR__ . '/../includes/api.php';

soPost();

$email = trim(filter_input(INPUT_POST, 'email', FILTER_UNSAFE_RAW) ?? '');
$password = filter_input(INPUT_POST, 'password', FILTER_UNSAFE_RAW) ?? '';

if ($email === '' || $password === '') {
    erro('Preenche o email e a password.');
}

$utilizador = Auth::credenciais($email, $password);
if (!$utilizador) {
    erro('Email ou password incorretos.');
}

responder([
    'token' => TokensApi::criar($utilizador['id']),
    'id' => (int) $utilizador['id'],
    'nome' => $utilizador['nome_utilizador'],
]);
