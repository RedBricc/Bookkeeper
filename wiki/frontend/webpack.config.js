const path = require('path');
const MiniCssExtractPlugin = require("mini-css-extract-plugin")
const webpack = require('webpack');

module.exports = (env, argv) => {
    return {
        entry: './src/index.js',
        module: {
            rules: [
                {
                    test: /\.css$/,
                    use: [
                        {
                            loader: MiniCssExtractPlugin.loader,
                        },
                        "css-loader",
                    ],
                },
            ],
        },
        plugins: [
            new MiniCssExtractPlugin({
                filename: 'css/main.[contenthash].css',
                chunkFilename: "[id].css",
            }),
            new webpack.DefinePlugin({
                APP_ENV: JSON.stringify(argv.mode),
            }),
        ],
        output: {
            clean: true,
            publicPath: "/assets/dist/",
            filename: 'bundle.[contenthash].js',
            path: path.resolve(__dirname, 'assets/dist'),
        },
    }
};
