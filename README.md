cach ban goi tin log in: POST /login

curl -X POST http://localhost:8080/login \
-H "Content-Type: application/json" \
-d '{"username":"dung","password":"123456"}'

server se tra ve chuoi:
{
"message": "Dang nhap thanh cong!",
"token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxIiwidXNlcm5hbWUiOiJkdW5nIiwicm9sZSI6IlVTRVIifQ.xyz123..."
}

cach ban goi tin luu ghi chu : POST /notes

curl -i -X POST http://localhost:8080/notes \
-H "Content-Type: application/json" \
-H "Authorization: Bearer <DAN_TOKEN_VAO_DAY>" \
-d '{"content":"Bi mat cua Dung: Hom nay toi da tu code duoc JWT!"}'
