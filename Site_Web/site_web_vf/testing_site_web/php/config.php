<?php



try {
    $pdo = new PDO(
        'mysql:host=localhost;dbname=inteligents_transport_10;charset=utf8',
        'root',      // nom d'utilisateur MySQL
        '200516'     // mot de passe MySQL
    );
    // Afficher les erreurs SQL comme des exceptions
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    // Retourner les résultats sous forme de tableau associatif
    $pdo->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);

} catch (PDOException $e) {
    header('Content-Type: application/json');
    exit(json_encode(['ok' => false, 'msg' => 'Erreur base de données : ' . $e->getMessage()]));
}
?>
