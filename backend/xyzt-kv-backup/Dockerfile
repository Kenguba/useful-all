FROM debian:bookworm-slim AS build
RUN apt-get update && apt-get install -y --no-install-recommends g++ libleveldb-dev libssl-dev && rm -rf /var/lib/apt/lists/*
COPY main.cpp /src/main.cpp
RUN g++ -O2 -std=c++17 -o /xyzt-kv-backup /src/main.cpp -lleveldb -lssl -lcrypto -lpthread
FROM debian:bookworm-slim
RUN apt-get update && apt-get install -y --no-install-recommends libleveldb1d libssl3 ca-certificates curl && rm -rf /var/lib/apt/lists/*
COPY --from=build /xyzt-kv-backup /usr/local/bin/xyzt-kv-backup
ENV KV_DIR=/data KV_PORT=4421
EXPOSE 4421
CMD ["xyzt-kv-backup"]
