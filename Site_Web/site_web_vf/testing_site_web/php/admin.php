<?php

session_start();
require 'config.php';
header('Content-Type: application/json');

// Vérifier que l'utilisateur est bien connecté en tant qu'admin
if (!isset($_SESSION['role']) || $_SESSION['role'] !== 'admin') {
    exit(json_encode(['ok' => false, 'msg' => 'Accès refusé : vous devez être admin']));
}

$do = $_GET['do'] ?? '';

// --- Récupérer la liste des étudiants ---
if ($do === 'etudiants') {
    $stmt = $pdo->query("SELECT prenom_etd AS prenom, email_etd AS email FROM etudiant ORDER BY prenom_etd");
    $list = $stmt->fetchAll();
    echo json_encode(['ok' => true, 'list' => $list]);
    exit;
}

// --- Récupérer la liste des chauffeurs ---
if ($do === 'chauffeurs') {
    $stmt = $pdo->query("SELECT prenom_chf AS prenom, email_chf AS email FROM chauffeur ORDER BY prenom_chf");
    $list = $stmt->fetchAll();
    echo json_encode(['ok' => true, 'list' => $list]);
    exit;
}

// Action inconnue
echo json_encode(['ok' => false, 'msg' => 'Action non reconnue']);
?>
