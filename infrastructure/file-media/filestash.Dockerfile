FROM golang:1.27.4-trixie AS build
WORKDIR /src
RUN git init && git remote add origin https://github.com/mickael-kerjean/filestash && \
    git fetch --depth=1 origin 331fb8be7255a0a24a16c3f7c1e6710ffec428c6 && git checkout --detach FETCH_HEAD
RUN apt-get update && apt-get install -y --no-install-recommends \
    libjpeg-dev libtiff-dev libpng-dev libwebp-dev libraw-dev libheif-dev libgif-dev libvips-dev \
    libavcodec-dev libavdevice-dev libavfilter-dev libavformat-dev libswresample-dev libswscale-dev libavutil-dev
RUN go get golang.org/x/net@v0.63.0 google.golang.org/grpc@v1.85.0 \
    github.com/klauspost/compress@v1.20.5 github.com/go-git/go-git/v6@v6.0.0-alpha.5 && \
    make init && CGO_LDFLAGS_ALLOW='-l:lib[a-zA-Z0-9_+]+[.]a' make build

FROM machines/filestash@sha256:1c13ffb6ee98e28a3e4e0d338b536332b3d3fc41ad5cbe4c91d3a293eb87ee2f
COPY --from=build --chown=filestash:filestash --chmod=0730 /src/dist/filestash /app/filestash
USER root
# Intel's full VA-API driver is needed for hardware encoding on HD Graphics 530.
RUN sed -i -e 's/^Suites: stable/Suites: trixie/' -e 's/ stable/ trixie/g' -e 's/^Components: main$/Components: main non-free/' /etc/apt/sources.list.d/debian.sources \
    && apt-get update \
    && apt-get upgrade -y \
    && apt-get install -y --no-install-recommends intel-media-va-driver-non-free vainfo \
    && rm -rf /var/lib/apt/lists/*
ENV LIBVA_DRIVER_NAME=iHD
USER filestash
