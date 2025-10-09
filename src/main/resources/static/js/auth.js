const authContainer = document.getElementById('authContainer');

function switchToSignup() {
    authContainer.classList.add('signup-mode');
}

function switchToLogin() {
    authContainer.classList.remove('signup-mode');
}

// Password confirmation validation
document.getElementById('signupForm').addEventListener('submit', function(e) {
    const password = document.getElementById('password').value;
    const confirmPassword = document.getElementById('confirmPassword').value;
    
    if (password !== confirmPassword) {
        e.preventDefault();
        alert('Passwords do not match!');
        return false;
    }
});

// Initialize based on server-side conditions
document.addEventListener('DOMContentLoaded', function() {
    // Show signup form if there are signup errors
    const hasSignupError = /*[[${error != null}]]*/ false;
    const isSignUpMode = /*[[${isSignUp}]]*/ false;
    
    if (hasSignupError || isSignUpMode) {
        switchToSignup();
    }
});