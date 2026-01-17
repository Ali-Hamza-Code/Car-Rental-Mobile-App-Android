<?php
require_once '../../config/database.php';
setHeaders();

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(['success' => false, 'message' => 'Invalid request method']);
    exit;
}

$data = json_decode(file_get_contents('php://input'), true);

// Validate required fields
$required = [
    'user_id',
    'car_id',
    'pickup_location_id',
    'dropoff_location_id',
    'pickup_date',
    'pickup_time',
    'dropoff_date',
    'dropoff_time'
];

foreach ($required as $field) {
    if (empty($data[$field])) {
        echo json_encode(['success' => false, 'message' => "Missing required field: $field"]);
        exit;
    }
}

$conn = getConnection();

// Check if car is available
$stmt = $conn->prepare("SELECT id, daily_price, is_available FROM cars WHERE id = ?");
$stmt->bind_param("i", $data['car_id']);
$stmt->execute();
$car = $stmt->get_result()->fetch_assoc();
$stmt->close();

if (!$car) {
    echo json_encode(['success' => false, 'message' => 'Car not found']);
    $conn->close();
    exit;
}

if (!$car['is_available']) {
    echo json_encode(['success' => false, 'message' => 'Car is not available']);
    $conn->close();
    exit;
}

// Check for overlapping bookings
$stmt = $conn->prepare("SELECT id FROM bookings WHERE car_id = ? AND status NOT IN ('cancelled', 'completed') 
    AND ((pickup_date <= ? AND dropoff_date >= ?) OR (pickup_date <= ? AND dropoff_date >= ?) 
    OR (pickup_date >= ? AND dropoff_date <= ?))");
$stmt->bind_param(
    "issssss",
    $data['car_id'],
    $data['dropoff_date'],
    $data['pickup_date'],
    $data['pickup_date'],
    $data['pickup_date'],
    $data['pickup_date'],
    $data['dropoff_date']
);
$stmt->execute();

if ($stmt->get_result()->num_rows > 0) {
    echo json_encode(['success' => false, 'message' => 'Car is already booked for these dates']);
    $stmt->close();
    $conn->close();
    exit;
}
$stmt->close();

// Calculate total days and price
$pickup = new DateTime($data['pickup_date']);
$dropoff = new DateTime($data['dropoff_date']);
$totalDays = max(1, $dropoff->diff($pickup)->days + 1);
$totalPrice = $totalDays * $car['daily_price'];

// Create booking
$sql = "INSERT INTO bookings (user_id, car_id, pickup_location_id, dropoff_location_id, 
        pickup_date, pickup_time, dropoff_date, dropoff_time, total_days, total_price, 
        status, payment_status, notes) 
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'pending', 'unpaid', ?)";

$stmt = $conn->prepare($sql);
$notes = isset($data['notes']) ? $data['notes'] : '';
$stmt->bind_param(
    "iiiissssids",
    $data['user_id'],
    $data['car_id'],
    $data['pickup_location_id'],
    $data['dropoff_location_id'],
    $data['pickup_date'],
    $data['pickup_time'],
    $data['dropoff_date'],
    $data['dropoff_time'],
    $totalDays,
    $totalPrice,
    $notes
);

if ($stmt->execute()) {
    $bookingId = $conn->insert_id;

    echo json_encode([
        'success' => true,
        'message' => 'Booking created successfully',
        'booking_id' => $bookingId,
        'total_days' => $totalDays,
        'total_price' => $totalPrice
    ]);
} else {
    echo json_encode(['success' => false, 'message' => 'Failed to create booking: ' . $stmt->error]);
}

$stmt->close();
$conn->close();
?>