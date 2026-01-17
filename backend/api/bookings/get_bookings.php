<?php
require_once '../../config/database.php';
setHeaders();

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    echo json_encode(['success' => false, 'message' => 'Invalid request method']);
    exit;
}

$conn = getConnection();

$userId = isset($_GET['user_id']) ? intval($_GET['user_id']) : null;
$employeeId = isset($_GET['employee_id']) ? intval($_GET['employee_id']) : null;
$status = isset($_GET['status']) ? $_GET['status'] : null;
$all = isset($_GET['all']) && $_GET['all'] === 'true';

$sql = "SELECT b.*, 
        c.name as car_name, c.brand, c.model, c.image_url, c.license_plate, c.daily_price,
        u.full_name as customer_name, u.email as customer_email, u.phone as customer_phone,
        e.full_name as employee_name,
        pl.name as pickup_location_name, pl.address as pickup_address,
        dl.name as dropoff_location_name, dl.address as dropoff_address
        FROM bookings b
        LEFT JOIN cars c ON b.car_id = c.id
        LEFT JOIN users u ON b.user_id = u.id
        LEFT JOIN users e ON b.employee_id = e.id
        LEFT JOIN locations pl ON b.pickup_location_id = pl.id
        LEFT JOIN locations dl ON b.dropoff_location_id = dl.id
        WHERE 1=1";

$params = [];
$types = "";

if (!$all && $userId) {
    $sql .= " AND b.user_id = ?";
    $params[] = $userId;
    $types .= "i";
}

if ($employeeId) {
    $sql .= " AND b.employee_id = ?";
    $params[] = $employeeId;
    $types .= "i";
}

if ($status) {
    $sql .= " AND b.status = ?";
    $params[] = $status;
    $types .= "s";
}

$sql .= " ORDER BY b.created_at DESC";

$stmt = $conn->prepare($sql);

if (!empty($params)) {
    $stmt->bind_param($types, ...$params);
}

$stmt->execute();
$result = $stmt->get_result();

$bookings = [];
while ($row = $result->fetch_assoc()) {
    $bookings[] = $row;
}

echo json_encode([
    'success' => true,
    'bookings' => $bookings
]);

$stmt->close();
$conn->close();
?>