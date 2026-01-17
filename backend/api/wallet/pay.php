<?php
require_once '../../config/database.php';
setHeaders();

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(['success' => false, 'message' => 'Invalid request method']);
    exit;
}

$data = json_decode(file_get_contents('php://input'), true);

if (empty($data['user_id']) || empty($data['booking_id'])) {
    echo json_encode(['success' => false, 'message' => 'User ID and Booking ID are required']);
    exit;
}

$userId = intval($data['user_id']);
$bookingId = intval($data['booking_id']);

$conn = getConnection();

// Get booking details
$stmt = $conn->prepare("SELECT total_price, payment_status FROM bookings WHERE id = ? AND user_id = ?");
$stmt->bind_param("ii", $bookingId, $userId);
$stmt->execute();
$booking = $stmt->get_result()->fetch_assoc();
$stmt->close();

if (!$booking) {
    echo json_encode(['success' => false, 'message' => 'Booking not found']);
    $conn->close();
    exit;
}

if ($booking['payment_status'] === 'paid') {
    echo json_encode(['success' => false, 'message' => 'Booking already paid']);
    $conn->close();
    exit;
}

$amount = floatval($booking['total_price']);

// Get user wallet balance
$stmt = $conn->prepare("SELECT wallet_balance FROM users WHERE id = ?");
$stmt->bind_param("i", $userId);
$stmt->execute();
$user = $stmt->get_result()->fetch_assoc();
$stmt->close();

if (floatval($user['wallet_balance']) < $amount) {
    echo json_encode([
        'success' => false,
        'message' => 'Insufficient wallet balance',
        'required' => $amount,
        'available' => floatval($user['wallet_balance'])
    ]);
    $conn->close();
    exit;
}

// Start transaction
$conn->begin_transaction();

try {
    // Deduct from wallet
    $stmt = $conn->prepare("UPDATE users SET wallet_balance = wallet_balance - ? WHERE id = ?");
    $stmt->bind_param("di", $amount, $userId);
    $stmt->execute();
    $stmt->close();

    // Update booking payment status
    $stmt = $conn->prepare("UPDATE bookings SET payment_status = 'paid', status = 'confirmed' WHERE id = ?");
    $stmt->bind_param("i", $bookingId);
    $stmt->execute();
    $stmt->close();

    // Create transaction record
    $description = "Payment for booking #" . $bookingId;
    $stmt = $conn->prepare("INSERT INTO wallet_transactions (user_id, type, amount, description, booking_id) VALUES (?, 'payment', ?, ?, ?)");
    $stmt->bind_param("idsi", $userId, $amount, $description, $bookingId);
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
        'message' => 'Payment successful',
        'new_balance' => floatval($newBalance)
    ]);
} catch (Exception $e) {
    $conn->rollback();
    echo json_encode(['success' => false, 'message' => 'Payment failed: ' . $e->getMessage()]);
}

$conn->close();
?>