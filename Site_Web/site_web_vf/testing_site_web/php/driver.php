<?php


session_start();
require 'config.php';
header('Content-Type: application/json');

// Vérifier que l'utilisateur est bien connecté en tant que chauffeur
if (!isset($_SESSION['role']) || $_SESSION['role'] !== 'chauffeur') {
    exit(json_encode(['ok' => false, 'msg' => 'Accès refusé : vous devez être chauffeur']));
}

$id_chauffeur = $_SESSION['id'];
$do = $_GET['do'] ?? '';

// --- Récupérer les trajets du chauffeur connecté ---
if ($do === 'get') {
    $stmt = $pdo->prepare("
        SELECT
            t.id_traj,
            t.lieu_dpr              AS depart,
            t.destination           AS dest,
            COALESCE(r.statut, 'a_venir') AS statut
        FROM possede p
        JOIN trajet t ON p.id_traj = t.id_traj
        LEFT JOIN reservation r ON r.id_traj = t.id_traj
        WHERE p.id_chf = ?
    ");
    $stmt->execute([$id_chauffeur]);
    $rows = $stmt->fetchAll();

    // Compter les totaux
    $total   = count($rows);
    $encours = 0;
    foreach ($rows as $row) {
        if ($row['statut'] === 'en_cours') $encours++;
    }

    // Formater la liste
    $list = [];
    foreach ($rows as $row) {
        $list[] = [
            'id'     => $row['id_traj'],
            'depart' => $row['depart'],
            'dest'   => $row['dest'],
            'statut' => $row['statut']
        ];
    }

    echo json_encode(['ok' => true, 'total' => $total, 'encours' => $encours, 'list' => $list]);
    exit;
}

// Action inconnue
echo json_encode(['ok' => false, 'msg' => 'Action non reconnue']);
?>
