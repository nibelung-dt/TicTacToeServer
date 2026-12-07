

POST	/auth/register	регистрация → токен
POST	/auth/login	вход → токен
GET	/lobby/getUsers	все пользователи
GET	/lobby/getActiveUsers	кто онлайн
POST	/api/invites	создать приглашение
GET	/api/invites/pending	входящие
POST	/api/invites/{id}/accept	принять
POST	/api/invites/{id}/decline	отклонить


STOMP — handshake ws://host/ws, токен в заголовке CONNECT

клиент → сервер	subscribe /app/lobby	снимок онлайн-списка в ответ на подписку
сервер → клиент	/topic/lobby	online/offline
сервер → клиент	/user/queue/invite	входящее приглашение
сервер → клиент	/user/queue/gameStarted	gameId + твой символ
сервер → клиент	/user/queue/madeMove	полное состояние игры
сервер → клиент	/user/queue/errors	текст ошибки
клиент → сервер	send /app/game/{gameId}/move	{ "cell": 0..8 }