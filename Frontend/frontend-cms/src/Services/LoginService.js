import axios from 'axios';

const LOGIN_API_BASE_URL = 'http://localhost:9098/app/signin';

class LoginService {
  validateUser(username, password) {
    const credentials = {
      username,
      password,
    };

    const customConfig = {
      headers: {
        'Content-Type': 'application/json',
      },
    };

    return axios
      .post(LOGIN_API_BASE_URL, JSON.stringify(credentials), customConfig)
      .then((response) => {
        console.log('Response:', response.data); // Log the response data
        if (response.data.accessToken) {
          console.log('token', response.data.accessToken);

          // Store the authorization token in browser local storage
          localStorage.setItem('accessToken', response.data.accessToken);
          console.log('token', response.data.accessToken);
          const accessToken = localStorage.getItem('accessToken');
          console.log('LocalaccessToken', accessToken);
          return true; // Login successful
        }
        return false; // Invalid credentials
      })
      .catch((error) => {
        console.log('Error:', error); // Log the error
        return false; // Invalid credentials
      });
  }
}

const loginService = new LoginService();

export default loginService;
