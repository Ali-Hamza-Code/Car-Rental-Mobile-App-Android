<?php
require_once '../../config/database.php';
setHeaders();

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    echo json_encode(['success' => false, 'message' => 'Invalid request method']);
    exit;
}

if (empty($_GET['user_id'])) {
    echo json_encode(['success' => false, 'message' => 'User ID is required']);
    exit;
}

$userId = intval($_GET['user_id']);
$conn = getConnection();

$stmt = $conn->prepare("SELECT wallet_balance FROM users WHERE id = ?");
$stmt->bind_param("i", $userId);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows === 0) {
    echo json_encode(['success' => false, 'message' => 'User not found']);
    $stmt->close();
    $conn->close();
    exit;
}

$user = $result->fetch_assoc();
$stmt->close();

// Get recent transactions
$stmt = $conn->prepare("SELECT wt.*, b.id as booking_ref FROM wallet_transactions wt 
    LEFT JOIN bookings b ON wt.booking_id = b.id 
    WHERE wt.user_id = ? ORDER BY wt.created_at DESC LIMIT 20");
$stmt->bind_param("i", $userId);
$stmt->execute();
$transResult = $stmt->get_result();

$transactions = [];
while ($row = $transResult->fetch_assoc()) {
    $transactions[] = $row;
}
$stmt->close();

echo json_encode([
    'success' => true,
    'balance' => floatval($user['wallet_balance']),
    'transactions' => $transactions
]);

$conn->close();
?>