// Import the functions you need from the SDKs you need
import { initializeApp } from "firebase/app";
import { getAuth } from 'firebase/auth'
// TODO: Add SDKs for Firebase products that you want to use
// https://firebase.google.com/docs/web/setup#available-libraries

// Your web app's Firebase configuration
const firebaseConfig = {
  apiKey: "AIzaSyAohTx3Rs0Qz9UC0ak2KzqaZ4hpk8CKFsY",
  authDomain: "ticketpulse-98a2f.firebaseapp.com",
  projectId: "ticketpulse-98a2f",
  storageBucket: "ticketpulse-98a2f.firebasestorage.app",
  messagingSenderId: "643724423041",
  appId: "1:643724423041:web:f49f51470a9333318e8280"
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);
export const auth = getAuth(app)