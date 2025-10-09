document.addEventListener('DOMContentLoaded', function() {
    console.log('=== FORM INITIALIZATION ===');
    
    const checkInDate = document.getElementById('checkInDate');
    const checkOutDate = document.getElementById('checkOutDate');
    const stayDays = document.getElementById('stayDays');
    const stayDaysDisplay = document.getElementById('stayDaysDisplay');
    const form = document.getElementById('reservationForm');

    console.log('Check-in value:', checkInDate.value);
    console.log('Check-out value:', checkOutDate.value);
    console.log('Stay days value:', stayDays.value);

    // Set minimum date to today for new reservations
    const today = new Date().toISOString().split('T')[0];
    checkInDate.setAttribute('min', today);
    checkOutDate.setAttribute('min', today);

    function calculateStayDays() {
        console.log('Calculating stay days...');
        if (checkInDate.value && checkOutDate.value) {
            const checkIn = new Date(checkInDate.value);
            const checkOut = new Date(checkOutDate.value);
            const timeDiff = checkOut.getTime() - checkIn.getTime();
            const dayDiff = Math.ceil(timeDiff / (1000 * 3600 * 24));

            console.log('Check-in:', checkIn);
            console.log('Check-out:', checkOut);
            console.log('Day difference:', dayDiff);

            if (dayDiff > 0) {
                stayDays.value = dayDiff;
                stayDaysDisplay.value = dayDiff + ' day(s)';
            } else {
                stayDays.value = 1;
                stayDaysDisplay.value = 'Invalid dates';
            }
        }
    }

    // Update minimum checkout date when checkin changes
    checkInDate.addEventListener('change', function() {
        console.log('Check-in date changed to:', checkInDate.value);
        const minCheckout = new Date(checkInDate.value);
        minCheckout.setDate(minCheckout.getDate() + 1);
        checkOutDate.setAttribute('min', minCheckout.toISOString().split('T')[0]);
        calculateStayDays();
    });

    checkOutDate.addEventListener('change', function() {
        console.log('Check-out date changed to:', checkOutDate.value);
        calculateStayDays();
    });

    // Calculate initial stay days if both dates are present (for edit mode)
    if (checkInDate.value && checkOutDate.value) {
        console.log('Initial calculation triggered');
        calculateStayDays();
    }

    // Form validation before submit
    form.addEventListener('submit', function(e) {
        console.log('=== FORM SUBMIT ===');
        console.log('Form action:', form.action);
        console.log('Room Type:', document.getElementById('roomType').value);
        console.log('Num Rooms:', document.getElementById('numRooms').value);
        console.log('Check-in:', checkInDate.value);
        console.log('Check-out:', checkOutDate.value);
        console.log('Stay Days:', stayDays.value);
        
        if (checkInDate.value && checkOutDate.value) {
            const checkIn = new Date(checkInDate.value);
            const checkOut = new Date(checkOutDate.value);
            
            if (checkOut <= checkIn) {
                e.preventDefault();
                alert('Check-out date must be after check-in date');
                return false;
            }
        }
    });
});