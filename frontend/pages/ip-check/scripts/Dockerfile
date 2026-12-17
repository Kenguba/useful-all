FROM python:3.12-alpine
WORKDIR /app
COPY dnsleak_server_container.py /app/dnsleak_server.py
EXPOSE 53/udp 53/tcp 8053/tcp
CMD ["python3", "/app/dnsleak_server.py"]
