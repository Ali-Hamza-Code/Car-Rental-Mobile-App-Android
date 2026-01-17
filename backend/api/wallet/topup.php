<?php
require_once '../../config/database.php';
setHeaders();

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(['success' => false, 'message' => 'Invalid request method']);
    exit;
}

$data = json_decode(file_get_contents('php://input'), true);

if (empty($data['user_id']) || empty($data['amount'])) {
    echo json_encode(['success' => false, 'message' => 'User ID and amount are required']);
    exit;
}

$userId = intval($data['user_id']);
$amount = floatval($data['amount']);

if ($amount <= 0) {
    echo json_encode(['success' => false, 'message' => 'Amount must be positive']);
    exit;
}

$conn = getConnection();

// Start transaction
$conn->begin_transaction();

try {
    // Update wallet balance
    $stmt = $conn->prepare("UPDATE users SET wallet_balance = wallet_balance + ? WHERE id = ?");
    $stmt->bind_param("di", $amount, $userId);
    $stmt->execute();
    $stmt->close();

    // Create transaction record
    $description = "Wallet top-up";
    $stmt = $conn->prepare("INSERT INTO wallet_transactions (user_id, type, amount, description) VALUES (?, 'topup', ?, ?)");
    $stmt->bind_param("ids", $userId, $amount, $description);
    $stmt->execute();
    $stmt->close();

    // Get new balance
    $stmt = $conn->prepare("SELECT wallet_balance FROM users WHERE id = ?");
    $stmt->bind_param("i", $userId);
    $stmt->execute();
    $newBalance = $stmt->get_result()->fetch_assoc()['wallet_balance'];
    $stmt->close();

    $conn->commit();

    echo json_encode([
        'success' => true,
        'message' => 'Wallet topped up successfully',
        'new_balance' => floatval($newBalance)
    ]);
} catch (Exception $e) {
    $conn->rollback();
    echo json_encode(['success' => false, 'message' => 'Top-up failed: ' . $e->getMessage()]);
}

$conn->close();
?>