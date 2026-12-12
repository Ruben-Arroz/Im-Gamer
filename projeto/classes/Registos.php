<?php

// registos das coisas importantes, para ver no admin
// os pedidos às apis só ficam quando falham, as contas e as tarefas do dia ficam quando correm bem ou mal
// só ficam os últimos 200, é para ver os problemas recentes e não para guardar tudo
class Registos
{
    const MAXIMO = 200;
    const POR_PAGINA = 50;
    const TIPOS = ['api' => 'APIs', 'conta' => 'Contas', 'tarefa' => 'Tarefas do dia'];

    public static function registar(string $tipo, string $origem, string $mensagem, bool $sucesso = false): void
    {
        $dados = [
            'tipo' => $tipo,
            'origem' => mb_substr($origem, 0, 100),
            'mensagem' => mb_substr($mensagem, 0, 255),
            'sucesso' => $sucesso ? 1 : 0,
        ];

        try {
            $pdo = Database::ligar();

            // a mesma coisa na última hora só soma mais uma vez, senão a lista enchia com o mesmo
            $stmt = $pdo->prepare('UPDATE Registos SET vezes = vezes + 1, data = NOW()
                WHERE tipo = :tipo AND origem = :origem AND mensagem = :mensagem AND sucesso = :sucesso AND data > NOW() - INTERVAL 1 HOUR');
            $stmt->execute($dados);
            if ($stmt->rowCount()) {
                return;
            }

            $stmt = $pdo->prepare('INSERT INTO Registos (tipo, origem, mensagem, sucesso) VALUES (:tipo, :origem, :mensagem, :sucesso)');
            $stmt->execute($dados);

            // apaga os mais antigos
            $pdo->exec('DELETE FROM Registos WHERE id NOT IN
                (SELECT id FROM (SELECT id FROM Registos ORDER BY id DESC LIMIT ' . self::MAXIMO . ') ultimos)');
        } catch (Throwable $erro) {
            // se a tabela não existir ou a bd falhar o site continua
            error_log($erro->getMessage());
        }
    }

    // com $tipo null são todos
    public static function listar(?string $tipo, bool $soErros, int $pagina): array
    {
        $condicoes = [];
        $parametros = [];
        if ($tipo) {
            $condicoes[] = 'tipo = :tipo';
            $parametros['tipo'] = $tipo;
        }
        if ($soErros) {
            $condicoes[] = 'sucesso = 0';
        }
        $onde = $condicoes ? 'WHERE ' . implode(' AND ', $condicoes) : '';

        try {
            $pdo = Database::ligar();
            $stmt = $pdo->prepare('SELECT COUNT(*) FROM Registos ' . $onde);
            $stmt->execute($parametros);
            $total = (int) $stmt->fetchColumn();

            $inicio = ($pagina - 1) * self::POR_PAGINA;
            $stmt = $pdo->prepare('SELECT * FROM Registos ' . $onde . ' ORDER BY data DESC LIMIT ' . self::POR_PAGINA . ' OFFSET ' . $inicio);
            $stmt->execute($parametros);

            return ['total' => $total, 'linhas' => $stmt->fetchAll()];
        } catch (Throwable $erro) {
            error_log($erro->getMessage());
            return ['total' => 0, 'linhas' => []];
        }
    }
}
